package qa;
import org.testng.annotations.*;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;
public class RegressionTest {
 RequestSpecification spec(){return new RequestSpecBuilder().setBaseUri(System.getProperty("api.base","http://127.0.0.1:8080")).addHeader("Authorization","Bearer "+System.getenv("QA_TOKEN")).build();}
 @DataProvider(parallel=true) public Object[][] products(){Object[][] a=new Object[50][1];for(int i=0;i<50;i++)a[i][0]=i+1;return a;}
 @Test(dataProvider="products") public void productContract(int id){given().spec(spec()).get("/products/"+id).then().statusCode(200).contentType("application/json").body(matchesJsonSchemaInClasspath("product.json")).body("id",equalTo(id)).body("price",equalTo(id*100)).body("stock",equalTo(id%7));}
 @Test(dataProvider="products") public void unauthorized(int id){given().baseUri(System.getProperty("api.base","http://127.0.0.1:8080")).header("Authorization","Bearer invalid").get("/products/"+id).then().statusCode(401).body("error",equalTo("unauthorized"));}
 @DataProvider(parallel=true) public Object[][] missing(){Object[][] a=new Object[40][1];for(int i=0;i<20;i++){a[i][0]=-i;a[i+20][0]=51+i;}return a;}
 @Test(dataProvider="missing") public void missingProduct(int id){given().spec(spec()).get("/products/"+id).then().statusCode(404).body("error",equalTo("missing"));}
 @DataProvider(parallel=true) public Object[][] invalid(){return new Object[][]{{"abc"},{"1.5"},{"1e3"},{"NaN"},{"null"},{"true"},{"2147483648"},{"-2147483649"},{"1_0"},{"0x10"}};}
 @Test(dataProvider="invalid") public void malformedId(String id){given().spec(spec()).get("/products/"+id).then().statusCode(400).body("error",equalTo("invalid id"));}
 @Test public void health(){given().baseUri(System.getProperty("api.base","http://127.0.0.1:8080")).get("/health").then().statusCode(200).body("status",equalTo("ok"));}
 @Test public void unsupportedMethod(){given().spec(spec()).post("/products/1").then().statusCode(405);}
}