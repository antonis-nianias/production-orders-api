package gr.antonis.productionorders;
import com.fasterxml.jackson.databind.*;import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class ProductionOrdersIntegrationTest{
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 private String register(String u) throws Exception{
  String body=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
   .content("{\"username\":\""+u+"\",\"email\":\""+u+"@example.com\",\"password\":\"password123\"}"))
   .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  return json.readTree(body).get("token").asText();}
 private JsonNode call(String token,MockHttpServletRequestBuilder req,int expected) throws Exception{
  String body=mvc.perform(req.header("Authorization","Bearer "+token)).andExpect(status().is(expected))
   .andReturn().getResponse().getContentAsString();
  return body.isBlank()?json.createObjectNode():json.readTree(body);}
 private long createProduct(String token,String sku,int stock) throws Exception{
  JsonNode p=call(token,post("/api/products").contentType(MediaType.APPLICATION_JSON).content(
   "{\"sku\":\""+sku+"\",\"name\":\"Panel\",\"description\":\"Oak\",\"unitPrice\":100.00,\"initialStock\":"+stock+"}"),201);
  return p.get("id").asLong();}
 private long createOrder(String token,long productId,int qty) throws Exception{
  JsonNode o=call(token,post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(
   "{\"title\":\"Kitchen doors\",\"customerName\":\"Hotel Aegean\",\"priority\":\"HIGH\",\"dueDate\":\""+LocalDate.now().plusDays(7)
   +"\",\"notes\":\"Rush\",\"assignedTo\":\"operator\",\"items\":[{\"productId\":"+productId+",\"quantity\":"+qty+"}]}"),201);
  assertThat(o.get("status").asText()).isEqualTo("DRAFT");
  assertThat(o.get("totalAmount").decimalValue()).isEqualByComparingTo("200.00");
  return o.get("id").asLong();}
 private JsonNode transition(String token,long id,String target,int expected) throws Exception{
  return call(token,post("/api/orders/"+id+"/transitions").contentType(MediaType.APPLICATION_JSON)
   .content("{\"targetStatus\":\""+target+"\",\"reason\":\"test\"}"),expected);}
 @Test void fullWorkflowReservesAndConsumesStock() throws Exception{
  String admin=register("admin1"); long product=createProduct(admin,"PANEL-1",10); long order=createOrder(admin,product,2);
  transition(admin,order,"COMPLETED",422); // cannot skip stages
  transition(admin,order,"CONFIRMED",200);
  JsonNode p=call(admin,get("/api/products/"+product),200);
  assertThat(p.get("availableStock").asInt()).isEqualTo(8);
  assertThat(p.get("reservedStock").asInt()).isEqualTo(2);
  transition(admin,order,"IN_PRODUCTION",200);
  transition(admin,order,"ON_HOLD",200);
  transition(admin,order,"QUALITY_CHECK",422); // must resume to IN_PRODUCTION first
  transition(admin,order,"IN_PRODUCTION",200);
  transition(admin,order,"QUALITY_CHECK",200);
  JsonNode done=transition(admin,order,"COMPLETED",200);
  assertThat(done.get("status").asText()).isEqualTo("COMPLETED");
  p=call(admin,get("/api/products/"+product),200);
  assertThat(p.get("reservedStock").asInt()).isEqualTo(0);
  JsonNode history=call(admin,get("/api/orders/"+order+"/history"),200);
  assertThat(history.size()).isGreaterThanOrEqualTo(7);
  JsonNode dashboard=call(admin,get("/api/dashboard"),200);
  assertThat(dashboard.get("totalOrders").asLong()).isEqualTo(1);}
 @Test void cancellingConfirmedOrderReleasesStock() throws Exception{
  String admin=register("admin2"); long product=createProduct(admin,"PANEL-2",5); long order=createOrder(admin,product,2);
  transition(admin,order,"CONFIRMED",200); transition(admin,order,"CANCELLED",200);
  JsonNode p=call(admin,get("/api/products/"+product),200);
  assertThat(p.get("availableStock").asInt()).isEqualTo(5);
  assertThat(p.get("reservedStock").asInt()).isEqualTo(0);}
 @Test void insufficientStockBlocksConfirmation() throws Exception{
  String admin=register("admin3"); long product=createProduct(admin,"PANEL-3",1); long order=createOrder(admin,product,2);
  transition(admin,order,"CONFIRMED",422);}
 @Test void viewerIsReadOnlyAndAnonymousIsRejected() throws Exception{
  register("admin4"); String viewer=register("viewer1");
  mvc.perform(get("/api/products")).andExpect(status().isUnauthorized());
  call(viewer,get("/api/products"),200);
  call(viewer,post("/api/products").contentType(MediaType.APPLICATION_JSON)
   .content("{\"sku\":\"X-1\",\"name\":\"X\",\"unitPrice\":1,\"initialStock\":1}"),403);}
 @Test void validationAndDuplicateSkuAreRejected() throws Exception{
  String admin=register("admin5"); createProduct(admin,"DUP-1",3);
  call(admin,post("/api/products").contentType(MediaType.APPLICATION_JSON)
   .content("{\"sku\":\"DUP-1\",\"name\":\"Again\",\"unitPrice\":1,\"initialStock\":1}"),409);
  call(admin,post("/api/products").contentType(MediaType.APPLICATION_JSON)
   .content("{\"sku\":\"\",\"name\":\"\",\"unitPrice\":-1,\"initialStock\":-2}"),400);}
 @Test void loginWorksAndWrongPasswordFails() throws Exception{
  register("admin6");
  mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
   .content("{\"username\":\"admin6\",\"password\":\"password123\"}")).andExpect(status().isOk())
   .andExpect(jsonPath("$.role").value("ADMIN"));
  mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
   .content("{\"username\":\"admin6\",\"password\":\"wrong-password\"}")).andExpect(status().isUnauthorized());}
}
