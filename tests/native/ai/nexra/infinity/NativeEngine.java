package ai.nexra.infinity;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
public class NativeEngine {
    private int updates=0;
    public native byte[] generate(byte[] path, byte[] history, int threads, int context, int limit);
    public native void cancel();
    public native void reset();
    public void onProgress(byte[] bytes) {
        if(bytes.length==0) throw new AssertionError("Empty progress");
        updates++;
    }
    public static void main(String[] args) {
        System.load(Path.of(args[0]).toAbsolutePath().toString());
        NativeEngine e = new NativeEngine();
        e.reset();
        byte[] b=e.generate(args[1].getBytes(StandardCharsets.UTF_8),
            "Answer briefly. What is two plus two? Give the number 4 if that is the result.".getBytes(StandardCharsets.UTF_8),4,1024,64);
        if(b==null||b.length==0) throw new AssertionError("Empty model response");
        String response=new String(b,StandardCharsets.UTF_8);
        if(!response.contains("4")) throw new AssertionError("Model did not produce expected arithmetic token: "+response);
        System.out.println("Model response: "+response);
        System.out.println("Streaming updates: "+e.updates);
        e.cancel();
        try { e.generate(args[1].getBytes(StandardCharsets.UTF_8),"Cancelled".getBytes(StandardCharsets.UTF_8),2,1024,16); throw new AssertionError("Cancel did not throw"); }
        catch(IllegalStateException expected){ System.out.println("Cancelled generation was rejected."); }
    }
}
