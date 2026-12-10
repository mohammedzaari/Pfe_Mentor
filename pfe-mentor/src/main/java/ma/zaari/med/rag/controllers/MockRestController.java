package ma.zaari.med.rag.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RequestMapping("mock")
@RestController
public class MockRestController {
	
	
	@GetMapping()
	String mockController() {
		return "<h1>Mock Controller</h1>";
	}
	

}
