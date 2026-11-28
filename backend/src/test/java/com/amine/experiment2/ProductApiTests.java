package com.amine.experiment2;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.mock.web.MockMultipartFile;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest @AutoConfigureMockMvc @Transactional
class ProductApiTests {
 @Autowired MockMvc api;
 @Autowired ObjectMapper json;
 @Test void databaseCrudSearchAndStatistics() throws Exception {
   api.perform(get("/api/products")).andExpect(status().isOk());
   String body="{\"name\":\"Integration fixture\",\"category\":\"Test\",\"description\":\"Unique test description\",\"price\":12.50,\"stock\":4,\"imageUrl\":\"https://example.com/image.jpg\"}";
   var result=api.perform(post("/api/products").contentType("application/json").content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.createdAt").isNotEmpty()).andReturn();
   long id=json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
   api.perform(get("/api/products/"+id)).andExpect(jsonPath("$.imageUrl").value("https://example.com/image.jpg"));
   api.perform(get("/api/products/search").param("keyword","Unique test description")).andExpect(jsonPath("$[0].id").value(id));
   api.perform(put("/api/products/"+id).contentType("application/json").content(body.replace("12.50","15.00").replace(",\"imageUrl\":\"https://example.com/image.jpg\"",""))).andExpect(status().isOk());
   api.perform(get("/api/products/"+id)).andExpect(jsonPath("$.price").value(15)).andExpect(jsonPath("$.imageUrl").value("https://example.com/image.jpg"));
   api.perform(get("/api/products/stats")).andExpect(status().isOk()).andExpect(jsonPath("$.totalStock").isNumber()).andExpect(jsonPath("$.categories").isMap());
   api.perform(delete("/api/products/"+id)).andExpect(status().isNoContent());
   api.perform(get("/api/products/"+id)).andExpect(status().isNotFound());
 }
 @Test void rejectsInvalidInputAndImages() throws Exception {
   api.perform(post("/api/products").contentType("application/json").content("{}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.name").exists());
   api.perform(multipart("/api/uploads").file(new MockMultipartFile("file","bad.png","image/png","not an image".getBytes()))).andExpect(status().isBadRequest());
   byte[] png=java.util.Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jRZkAAAAASUVORK5CYII=");
   api.perform(multipart("/api/uploads").file(new MockMultipartFile("file","test.png","image/png",png))).andExpect(status().isCreated()).andExpect(jsonPath("$.imageUrl").exists());
 }
 @Test void invalidUrlsNegativeStockAndMissingRecords() throws Exception {
   for (String url : new String[]{"javascript:alert(1)","https://", "https://user:password@example.com/a.jpg"}) {
     String body=json.writeValueAsString(java.util.Map.of("name","Invalid fixture","category","Test","price",1,"stock",0,"imageUrl",url));
     api.perform(post("/api/products").contentType("application/json").content(body)).andExpect(status().isBadRequest());
   }
   api.perform(post("/api/products").contentType("application/json").content("{\"name\":\"Bad stock\",\"category\":\"Test\",\"price\":1,\"stock\":-1}")).andExpect(status().isBadRequest());
   api.perform(delete("/api/products/9223372036854775807")).andExpect(status().isNotFound());
   api.perform(multipart("/api/uploads").file(new MockMultipartFile("file","big.jpg","image/jpeg",new byte[5242881]))).andExpect(status().isBadRequest());
 }
}
