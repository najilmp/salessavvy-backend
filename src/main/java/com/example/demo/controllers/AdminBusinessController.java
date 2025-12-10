package com.example.demo.controllers;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.services.AdminBusinessService;

@RestController
@RequestMapping("/admin/business")
public class AdminBusinessController {

	private final AdminBusinessService adminBusinessService;

	public AdminBusinessController(AdminBusinessService adminBusinessService) {
		this.adminBusinessService = adminBusinessService;
	}
	
	@GetMapping("/monthly")
	public ResponseEntity<?> getMonthlyBusiness(@RequestParam int month, @RequestParam int year) {
		try {
			System.out.println("aaa");
			Map<String, Object> businessReport = adminBusinessService.calculateMonthlyBusiness(month, year);
			System.out.println("eee");
			if (businessReport.isEmpty()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                                 .body(Map.of("error", "No data found"));
	        }
			return ResponseEntity.status(HttpStatus.OK).body(businessReport);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong!");
		}
	}
	
	@GetMapping("/daily")
	public ResponseEntity<?> getDailyBusiness(@RequestParam String date) {
		try {
			System.out.println(date);
			LocalDate localDate = LocalDate.parse(date);
			System.out.println(localDate);
			Map<String, Object> businessReport = adminBusinessService.calculateDailyBusiness(localDate);
			if (businessReport.isEmpty()) {
				System.out.println("qqqqq");
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                                 .body(Map.of("error", "No data found"));
	        }
			System.out.println("qqqqq");
			return ResponseEntity.status(HttpStatus.OK).body(businessReport);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong!");
		}
	}
	
	@GetMapping("/yearly")
	public ResponseEntity<?> getYearlyBusiness(@RequestParam int year) {
		try {
			Map<String, Object> businessReport = adminBusinessService.calculateYearlyBusiness(year);
			if (businessReport.isEmpty()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                                 .body(Map.of("error", "No data found"));
	        }
			return ResponseEntity.status(HttpStatus.OK).body(businessReport);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong!");
		}
	}
	
	@GetMapping("/overall")
	public ResponseEntity<?> getOverallBusiness() {
		try {
			Map<String, Object> businessReport = adminBusinessService.calculateOverallBusiness();
			if (businessReport.isEmpty()) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                                 .body(Map.of("error", "No data found"));
	        }
			return ResponseEntity.status(HttpStatus.OK).body(businessReport);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong!");
		}
	}
	
}
