package ai.nexra.infinity

import android.os.Bundle
import android.content.ClipData
import android.content.ClipboardManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

private val Graphite=Color(0xFF101116)
private val Panel=Color(0xFF1B1C25)
private val Iris=Color(0xFFA69BFF)
private val Pearl=Color(0xFFF5F4FF)
private val Muted=Color(0xFFAAA6BA)
class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        setContent {MaterialTheme(colorScheme=darkColorScheme(primary=Iris,onPrimary=Graphite,background=Graphite,surface=Panel,onSurface=Pearl,onBackground=Pearl)){Workspace()}}
    }
}
@Composable private fun Workspace(vm:ChatState=viewModel()){
    var draft by remember{mutableStateOf("")}
    var menu by remember{mutableStateOf(false)}
    var clearDialog by remember{mutableStateOf(false)}
    var showModels by remember{mutableStateOf(false)}
    var exportText by remember{mutableStateOf("")}
    var showTools by remember{mutableStateOf(false)}
    var confirmDownload by remember{mutableStateOf(false)}
    var compactDownload by remember{mutableStateOf(false)}
    var confirmMemory by remember{mutableStateOf(false)}
    var factorySpec by remember{mutableStateOf("")}
    var githubToken by remember{mutableStateOf("")}
    var showFactory by remember{mutableStateOf(false)}
    val ctx=LocalContext.current
    var speechReady by remember{mutableStateOf(false)}
    val speech=remember{android.speech.tts.TextToSpeech(ctx.applicationContext){speechReady=it==android.speech.tts.TextToSpeech.SUCCESS}}
    DisposableEffect(speech){onDispose{speech.stop();speech.shutdown()}}
    val modelPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){it?.let(vm::importModel)}
    val txtPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")){it?.let{uri->vm.export(uri,exportText,false)}}
    val pdfPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")){it?.let{uri->vm.export(uri,exportText,true)}}
    val zipPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")){it?.let{uri->vm.export(uri,exportText,false,true)}}
    val docxPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.wordprocessingml.document")){it?.let{u->vm.export(u,exportText,false,office="docx")}}
    val xlsxPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")){it?.let{u->vm.export(u,exportText,false,office="xlsx")}}
    val factoryPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")){it?.let{u->vm.export(u,exportText,false,office="factory")}}
    if(showFactory)AlertDialog(onDismissRequest={showFactory=false;githubToken=""},title={Text("Compilar no GitHub")},text={Column{
        Text("A especificação deste app será enviada ao repositório público nexra. Não envie dados privados. O token não é salvo. Use token de acesso restrito ao repositório com Actions: write.")
        OutlinedTextField(githubToken,{githubToken=it},label={Text("Token GitHub")},singleLine=true,visualTransformation=androidx.compose.ui.text.input.PasswordVisualTransformation())
    }},confirmButton={TextButton(enabled=githubToken.length>=20,onClick={val t=githubToken;githubToken="";showFactory=false;vm.compileFactory(factorySpec,t)}){Text("Autorizar envio")}},dismissButton={TextButton(onClick={githubToken="";showFactory=false}){Text("Cancelar")}})
    val pngPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")){it?.let{u->vm.export(u,exportText,false,office="poster")}}
    val objPicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")){it?.let{u->vm.export(u,exportText,false,office="mesh")}}
    val filePicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){it?.let(vm::attachText)}
    if(confirmDownload)AlertDialog(onDismissRequest={confirmDownload=false},title={Text(if(compactDownload)"Instalar Qwen 2B" else "Instalar Qwen 4B")},text={Text("Download de aproximadamente "+(if(compactDownload)"1,31 GB" else "3,03 GB")+" do Hugging Face, verificado por SHA-256. Recomendamos Wi-Fi.")},confirmButton={TextButton(onClick={confirmDownload=false;vm.downloadModel(compactDownload)}){Text("Baixar")}},dismissButton={TextButton(onClick={confirmDownload=false}){Text("Cancelar")}})
    if(confirmMemory)AlertDialog(onDismissRequest={confirmMemory=false},title={Text("Apagar documentos indexados?")},confirmButton={TextButton(onClick={confirmMemory=false;vm.clearKnowledge()}){Text("Apagar")}},dismissButton={TextButton(onClick={confirmMemory=false}){Text("Cancelar")}})
    if(showTools)AlertDialog(onDismissRequest={showTools=false},title={Text("Ferramentas")},text={Column{
        TextButton(onClick={showTools=false;draft="/pesquisar "}){Text("Pesquisa Wikipédia · envia consulta")}
        TextButton(onClick={showTools=false;draft="/android "}){Text("App Android · tarefas, notas ou contador")}
        TextButton(onClick={showTools=false;draft="/projeto "}){Text("Criar projeto de código")}
        TextButton(onClick={showTools=false;draft="/planilha "}){Text("Criar planilha")}
        TextButton(onClick={showTools=false;draft="/calcular "}){Text("Calculadora offline")}
        TextButton(onClick={showTools=false;draft="/cartaz "}){Text("Cartaz tipográfico PNG")}
        TextButton(onClick={showTools=false;draft="/3d "}){Text("Malha 3D procedural OBJ")}
        TextButton(onClick={showTools=false;filePicker.launch(arrayOf("text/*","application/json"))}){Text("Indexar documento de texto")}
    }},confirmButton={TextButton(onClick={showTools=false}){Text("Fechar")}})
    val list=rememberLazyListState()
    LaunchedEffect(vm.turns.size,vm.streaming){if(vm.turns.isNotEmpty())list.scrollToItem(vm.turns.size-1+(if(vm.streaming.isNotEmpty())1 else 0))}
    if(showModels)AlertDialog(onDismissRequest={showModels=false},title={Text("Modelos locais")},text={Column{vm.installed.forEach { item -> TextButton(onClick={vm.selectModel(item);showModels=false}){Text(item.label+" · "+String.format("%.2f",item.bytes/1073741824.0)+" GiB")} };if(vm.installed.isEmpty())Text("Nenhum modelo importado.")}},confirmButton={TextButton(onClick={showModels=false;modelPicker.launch(arrayOf("*/*"))}){Text("Importar")}},dismissButton={TextButton(onClick={showModels=false}){Text("Fechar")}})
    if(clearDialog)AlertDialog(onDismissRequest={clearDialog=false},title={Text("Nova conversa?")},text={Text("O histórico atual será apagado.")},confirmButton={TextButton(onClick={vm.clear();clearDialog=false}){Text("Apagar")}},dismissButton={TextButton(onClick={clearDialog=false}){Text("Cancelar")}})
    Column(Modifier.fillMaxSize().background(Graphite).safeDrawingPadding().imePadding().padding(horizontal=16.dp)){
        Row(Modifier.fillMaxWidth().padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically){
            Image(painterResource(R.drawable.nexra_icon),null,Modifier.size(42.dp))
            Column(Modifier.weight(1f).padding(start=8.dp)){
                Text("nexra.",fontSize=24.sp,fontWeight=FontWeight.Bold,color=Pearl)
                Text(if(vm.modelLabel.isBlank())"INFINITY · IA local" else vm.modelLabel,maxLines=1,fontSize=11.sp,color=Muted)
            }
            Box{
                TextButton(onClick={menu=true}){Text("Opções")}
                DropdownMenu(expanded=menu,onDismissRequest={menu=false}){
                    DropdownMenuItem(text={Text("Modelos locais")},enabled=!vm.busy&&!vm.installing,onClick={menu=false;showModels=true})
                    DropdownMenuItem(text={Text("Importar GGUF")},enabled=!vm.busy&&!vm.installing,onClick={menu=false;modelPicker.launch(arrayOf("*/*"))})
                    if(!vm.hasBundledModel)DropdownMenuItem(text={Text("Baixar Qwen 4B (opcional)")},enabled=!vm.busy&&!vm.installing,onClick={menu=false;compactDownload=false;confirmDownload=true})
                    if(vm.hasBundledModel)DropdownMenuItem(text={Text("Preparar IA incluída")},enabled=!vm.busy&&!vm.installing,onClick={menu=false;vm.prepareBundled()})
                    if(!vm.hasBundledModel)DropdownMenuItem(text={Text("Baixar Qwen 2B · recuperação")},enabled=!vm.busy&&!vm.installing,onClick={menu=false;compactDownload=true;confirmDownload=true})
                    DropdownMenuItem(text={Text("Apagar memória de documentos")},enabled=!vm.busy&&!vm.installing,onClick={menu=false;confirmMemory=true})
                    DropdownMenuItem(text={Text("Compilações no GitHub")},onClick={menu=false;runCatching{ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse("https://github.com/ldemelo2004-design/nexra/actions/workflows/factory.yml")))}})
                    DropdownMenuItem(text={Text("Nova conversa")},enabled=!vm.busy&&!vm.installing,onClick={menu=false;clearDialog=true})
                }
            }
        }
        HorizontalDivider(color=Panel)
        Box(Modifier.weight(1f).fillMaxWidth()){
            if(vm.turns.isEmpty()){
                Column(Modifier.align(Alignment.Center).padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
                    Image(painterResource(R.drawable.nexra_icon),null,Modifier.size(88.dp))
                    Text("O que vamos criar hoje?",fontSize=25.sp,fontWeight=FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text("Inteligência além da conversa.",color=Muted)
                    Spacer(Modifier.height(20.dp))
                    if(vm.model.isBlank()&&vm.hasBundledModel){
                        if(vm.installing)Text("Preparando os pesos incluídos no APK, sem internet.",color=Muted,fontSize=13.sp)
                        else Button(onClick=vm::prepareBundled){Text("Preparar IA incluída")}
                    }else if(vm.model.isBlank())Button(onClick={modelPicker.launch(arrayOf("*/*"))},enabled=!vm.installing){Text("Importar modelo offline")}
                    else Text("Seu modelo está pronto para ser testado.",color=Muted,fontSize=13.sp)
                }
            }else LazyColumn(state=list,modifier=Modifier.fillMaxSize(),contentPadding=PaddingValues(vertical=12.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
                items(vm.turns){turn->
                    if(turn.role=="user")Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.End){
                        Surface(color=Panel,shape=RoundedCornerShape(20.dp),modifier=Modifier.widthIn(max=310.dp)){SelectionContainer{Text(turn.text,Modifier.padding(13.dp))}}
                    }else Column(Modifier.fillMaxWidth()){
                        Row(verticalAlignment=Alignment.CenterVertically){Image(painterResource(R.drawable.nexra_icon),null,Modifier.size(24.dp));Text("NEXRA",color=Iris,fontWeight=FontWeight.Bold,fontSize=12.sp)}
                        SelectionContainer{Text(turn.text,Modifier.padding(vertical=8.dp),lineHeight=23.sp)}
                        Row{
                            TextButton(onClick={ctx.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("NEXRA",turn.text))}){Text("Copiar")}
                            TextButton(onClick={exportText=turn.text;txtPicker.launch("nexra-resposta.txt")}){Text("TXT")}
                            TextButton(onClick={exportText=turn.text;pdfPicker.launch("nexra-resposta.pdf")}){Text("PDF")}
                            if(turn.text.contains("\"files\""))TextButton(onClick={runCatching{Artifacts.projectFiles(turn.text)}.onSuccess{exportText=turn.text;zipPicker.launch("nexra-projeto.zip")}.onFailure{vm.report("JSON de projeto incompleto ou inválido.")}}){Text("ZIP")}
                        }
                        Row{
                            TextButton(onClick={exportText=turn.text;docxPicker.launch("nexra-resposta.docx")}){Text("DOCX")}
                            TextButton(onClick={exportText=turn.text;xlsxPicker.launch("nexra-dados.xlsx")}){Text("XLSX")}
                        }
                        Row{
                            TextButton(enabled=speechReady,onClick={
                                val locale=java.util.Locale("pt","BR")
                                val voice=speech.voices?.filter{!it.isNetworkConnectionRequired&&it.locale.language==locale.language}?.maxByOrNull{it.quality}
                                if(voice==null)vm.report("Voz offline em português não instalada no Android.")
                                else{speech.voice=voice;speech.speak(turn.text.take(android.speech.tts.TextToSpeech.getMaxSpeechInputLength()),android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,"nexra")}
                            }){Text("Ouvir")}
                            TextButton(enabled=speechReady,onClick={speech.stop()}){Text("Silenciar")}
                            when(remember(turn.text){CreativeArtifacts.kind(turn.text)}){
                                "poster"->TextButton(onClick={exportText=turn.text;pngPicker.launch("nexra-cartaz.png")}){Text("PNG")}
                                "mesh"->TextButton(onClick={exportText=turn.text;objPicker.launch("nexra-modelo.obj")}){Text("OBJ")}
                            }
                        }
                        if(remember(turn.text){runCatching{AppFactory.spec(turn.text)}.isSuccess})Row{
                            TextButton(onClick={exportText=turn.text;factoryPicker.launch("nexra-android-source.zip")}){Text("Projeto Android")}
                            TextButton(enabled=!vm.busy&&!vm.installing,onClick={factorySpec=turn.text;showFactory=true}){Text("Compilar APK")}
                        }
                    }
                }
                if(vm.streaming.isNotEmpty())item{Column{Text("NEXRA · gerando",color=Iris,fontSize=12.sp);SelectionContainer{Text(vm.streaming,Modifier.padding(vertical=8.dp),lineHeight=23.sp)}}}
            }
        }
        if(vm.busy||vm.installing)LinearProgressIndicator(Modifier.fillMaxWidth().padding(bottom=8.dp))
        if(vm.status.isNotBlank())Text(vm.status,color=Muted,fontSize=12.sp,modifier=Modifier.padding(vertical=5.dp))
        Surface(color=Panel,shape=RoundedCornerShape(24.dp),modifier=Modifier.fillMaxWidth()){
            Column(Modifier.padding(8.dp)){
                OutlinedTextField(value=draft,onValueChange={draft=it},placeholder={Text("Pergunte ou crie…",color=Muted)},modifier=Modifier.fillMaxWidth(),maxLines=5,enabled=!vm.installing,colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Color.Transparent,unfocusedBorderColor=Color.Transparent,disabledBorderColor=Color.Transparent))
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    TextButton(onClick={showTools=true},enabled=!vm.busy&&!vm.installing){Text("+")}
                    TextButton(onClick={showModels=true},enabled=!vm.busy&&!vm.installing){Text("Modelo")}
                    Spacer(Modifier.weight(1f))
                    if(vm.busy||vm.installing)Button(onClick=vm::cancel){Text("Parar")}
                    else Button(enabled=draft.isNotBlank()&&!vm.installing,onClick={if(vm.model.isBlank()||!vm.connected)vm.send(draft)else{val previous=vm.turns.size;vm.send(draft);if(vm.turns.size>previous)draft=""}}){Text("Enviar")}
                }
            }
        }
        Text("Processamento no dispositivo · sem nuvem",fontSize=10.sp,color=Muted,modifier=Modifier.align(Alignment.CenterHorizontally).padding(vertical=6.dp))
    }
}
