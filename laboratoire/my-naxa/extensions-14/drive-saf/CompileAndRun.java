import javax.tools.ToolProvider;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.Comparator;
public class CompileAndRun {
 public static void main(String[] args) throws Exception {
  Path out=Files.createTempDirectory("naxa-drive-tests-");
  try {
   int result=ToolProvider.getSystemJavaCompiler().run(null,null,null,"-source","8","-target","8","-d",out.toString(),"ArchiveTransfer.java","ArchiveTransferTest.java");
   if(result!=0) throw new AssertionError("compile exit "+result);
   try(URLClassLoader loader=new URLClassLoader(new java.net.URL[]{out.toUri().toURL()})){
    Class.forName("cm.naxa.shared.backup.ArchiveTransferTest",true,loader).getMethod("main",String[].class).invoke(null,(Object)new String[0]);
   }
  } finally {try(var paths=Files.walk(out)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList())Files.delete(p);}}
 }
}
