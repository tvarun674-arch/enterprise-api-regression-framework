package qa;
import com.sun.net.httpserver.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
public class Api {
 public static void main(String[] args) throws Exception {
  var server=HttpServer.create(new InetSocketAddress("0.0.0.0",Integer.parseInt(System.getenv().getOrDefault("PORT","8080"))),0);
  server.createContext("/", e -> {
   int status=200; String body;
   String path=e.getRequestURI().getPath();
   if(path.equals("/health")) body="{\"status\":\"ok\"}";
   else if(!path.startsWith("/demo/") && (!("Bearer "+System.getenv("QA_TOKEN")).equals(e.getRequestHeaders().getFirst("Authorization")) || System.getenv("QA_TOKEN")==null)){status=401;body="{\"error\":\"unauthorized\"}";}
   else if(!e.getRequestMethod().equals("GET")){status=405;body="{\"error\":\"method\"}";}
   else if(path.startsWith("/products/") || path.startsWith("/demo/products/")){
    try {int id=Integer.parseInt(path.substring(path.lastIndexOf("/")+1)); if(id<1||id>50){status=404;body="{\"error\":\"missing\"}";}else body="{\"id\":"+id+",\"price\":"+(id*100)+",\"stock\":"+(id%7)+"}";}
    catch(NumberFormatException ex){status=400;body="{\"error\":\"invalid id\"}";}
   } else {status=404;body="{\"error\":\"missing\"}";}
   byte[] bytes=body.getBytes(StandardCharsets.UTF_8);e.getResponseHeaders().set("Content-Type","application/json"); if(path.startsWith("/demo/")){e.getResponseHeaders().set("Access-Control-Allow-Origin","https://varun-virtusa-qa-portfolio.vercel.app");e.getResponseHeaders().set("Vary","Origin");e.getResponseHeaders().set("Cache-Control","no-store");}e.sendResponseHeaders(status,bytes.length);try(var out=e.getResponseBody()){out.write(bytes);}
  });server.setExecutor(Executors.newFixedThreadPool(8));server.start();
 }
}