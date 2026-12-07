#include <jni.h>
#include <llama.h>
#include <atomic>
#include <string>
#include <vector>
#include <stdexcept>
#include <algorithm>
#include <memory>
static std::atomic<bool> cancelled{false};
static bool abort_cb(void*) { return cancelled.load(); }
static std::string bytes(JNIEnv* e,jbyteArray a) {
    auto n=e->GetArrayLength(a); std::string s(n,'\0');
    e->GetByteArrayRegion(a,0,n,reinterpret_cast<jbyte*>(s.data())); return s;
}
static jbyteArray result(JNIEnv* e,const std::string& s) {
    auto a=e->NewByteArray(static_cast<jsize>(s.size()));
    if(a) e->SetByteArrayRegion(a,0,static_cast<jsize>(s.size()),reinterpret_cast<const jbyte*>(s.data()));
    return a;
}
extern "C" JNIEXPORT void JNICALL Java_ai_nexra_infinity_NativeEngine_cancel(JNIEnv*,jobject) {cancelled.store(true);}
extern "C" JNIEXPORT void JNICALL Java_ai_nexra_infinity_NativeEngine_reset(JNIEnv*,jobject) {cancelled.store(false);}
extern "C" JNIEXPORT jbyteArray JNICALL Java_ai_nexra_infinity_NativeEngine_generate(JNIEnv* e,jobject self,jbyteArray path,jbyteArray history,jint threads,jint context,jint limit) {
    try {
        static const bool init=[](){llama_backend_init();return true;}(); (void)init;
        auto mp=llama_model_default_params(); mp.use_mmap=true; mp.n_gpu_layers=0;
        const auto p=bytes(e,path);
        std::unique_ptr<llama_model,decltype(&llama_model_free)> m(llama_model_load_from_file(p.c_str(),mp),llama_model_free);
        if(!m) throw std::runtime_error("Modelo incompatível ou memória insuficiente.");
        if(cancelled) throw std::runtime_error("Cancelado.");
        auto cp=llama_context_default_params(); cp.n_ctx=context; cp.n_batch=128; cp.n_ubatch=128; cp.n_threads=threads; cp.n_threads_batch=threads;
        cp.abort_callback=abort_cb; cp.abort_callback_data=nullptr;
        std::unique_ptr<llama_context,decltype(&llama_free)> c(llama_init_from_model(m.get(),cp),llama_free);
        if(!c) throw std::runtime_error("Não foi possível alocar o contexto.");
        const auto* vocab=llama_model_get_vocab(m.get());
        std::string user=bytes(e,history);
        std::vector<llama_chat_message> msgs={{"user",user.c_str()}};
        const char* tmpl=llama_model_chat_template(m.get(),nullptr);
        if(!tmpl) throw std::runtime_error("GGUF sem template de conversa.");
        int n=llama_chat_apply_template(tmpl,msgs.data(),msgs.size(),true,nullptr,0);
        if(n<=0 && std::string(tmpl).find("<|im_start|>")!=std::string::npos) {
            user="<|im_start|>user\\n"+user+"<|im_end|>\\n<|im_start|>assistant\\n<think>\\n\\n</think>\\n\\n";
            n=static_cast<int>(user.size());
            tmpl=nullptr;
        }
        if(n<=0 || n>262144) throw std::runtime_error("Template de conversa incompatível.");
        std::vector<char> formatted(n+1);
        if(tmpl) n=llama_chat_apply_template(tmpl,msgs.data(),msgs.size(),true,formatted.data(),formatted.size());
        else std::copy(user.begin(),user.end(),formatted.begin());
        if(n<=0 || n>=static_cast<int>(formatted.size())) throw std::runtime_error("Falha ao formatar contexto.");
        int count=-llama_tokenize(vocab,formatted.data(),n,nullptr,0,true,true);
        if(count<=0 || count+limit>context) throw std::runtime_error("Contexto excedido; reduza a mensagem.");
        std::vector<llama_token> tokens(count);
        count=llama_tokenize(vocab,formatted.data(),n,tokens.data(),tokens.size(),true,true);
        if(count<=0) throw std::runtime_error("Falha de tokenização.");
        for(int i=0;i<count;i+=128) {
            if(cancelled) throw std::runtime_error("Cancelado.");
            if(llama_decode(c.get(),llama_batch_get_one(tokens.data()+i,std::min(128,count-i)))!=0) throw std::runtime_error("Falha de processamento do contexto.");
        }
        std::unique_ptr<llama_sampler,decltype(&llama_sampler_free)> s(llama_sampler_chain_init(llama_sampler_chain_default_params()),llama_sampler_free);
        if(!s) throw std::runtime_error("Falha do amostrador.");
        llama_sampler_chain_add(s.get(),llama_sampler_init_top_k(40));
        llama_sampler_chain_add(s.get(),llama_sampler_init_top_p(0.9f,1));
        llama_sampler_chain_add(s.get(),llama_sampler_init_temp(0.65f));
        llama_sampler_chain_add(s.get(),llama_sampler_init_dist(LLAMA_DEFAULT_SEED));
        std::string out;
        auto cls=e->GetObjectClass(self);
        auto progress=e->GetMethodID(cls,"onProgress","([B)V");
        if(!progress) return nullptr;
        for(int i=0;i<limit&&!cancelled;i++) {
            auto t=llama_sampler_sample(s.get(),c.get(),-1);
            if(llama_vocab_is_eog(vocab,t)) break;
            char piece[512]; int len=llama_token_to_piece(vocab,t,piece,sizeof(piece),0,false);
            if(len>0) out.append(piece,len);
            else if(len<0 && len>-65536){std::vector<char> buf(-len);len=llama_token_to_piece(vocab,t,buf.data(),buf.size(),0,false);if(len>0)out.append(buf.data(),len);}
            if(i%8==7 && !out.empty()) {
                auto chunk=result(e,out);
                if(chunk){e->CallVoidMethod(self,progress,chunk);e->DeleteLocalRef(chunk);}
                if(e->ExceptionCheck()) return nullptr;
            }
            if(llama_decode(c.get(),llama_batch_get_one(&t,1))!=0) {if(cancelled)break;throw std::runtime_error("Falha durante geração.");}
        }
        if(cancelled) throw std::runtime_error("Cancelado.");
        return result(e,out);
    } catch(const std::exception& err) {e->ThrowNew(e->FindClass("java/lang/IllegalStateException"),err.what());return nullptr;}
}
