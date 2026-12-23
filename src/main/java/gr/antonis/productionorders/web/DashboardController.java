package gr.antonis.productionorders.web;
import gr.antonis.productionorders.service.OrderService;import gr.antonis.productionorders.web.Dtos.DashboardResponse;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController{
 private final OrderService service;public DashboardController(OrderService s){service=s;}
 @GetMapping DashboardResponse dashboard(){return service.dashboard();}
}
