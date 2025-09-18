package com.spring_ai;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class StudentCourseController {
	
	private final StudentCourseResource resource;
	
	public StudentCourseController(StudentCourseResource resource) {
		this.resource = resource;
	}
	
	@GetMapping("/ask")
	public ResponseEntity<String> askQuestion(@RequestParam String question) {
		System.out.println("Question: " + question);
		String htmlResponse = resource.processQuestion(question);
		return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(htmlResponse);
	}

}
