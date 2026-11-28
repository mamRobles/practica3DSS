package es.ugr.dss.dssshop.api;
import java.util.List;
import java.util.Map;

import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiProduct {
    @GET("api/products")
    Call<List<Product>> getProducts();
    @POST("api/checkout")
    Call<Map<String, Object>> checkout(@Header("Authorization") String auth,
                                       @Body Map<String, Object> request);
}
