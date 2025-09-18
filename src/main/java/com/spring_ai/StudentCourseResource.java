package com.spring_ai;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class StudentCourseResource {
	
	private final OllamaChatModel chatmodel;
	private final JdbcTemplate template;
	
	public StudentCourseResource(OllamaChatModel chatmodel, JdbcTemplate template) {
		this.chatmodel = chatmodel;
		this.template = template;
	}

	public String processQuestion(String question) {
		String prompt = """
				You have access to a database with tables:
				student(id, name),
				course(id, name),
				studentcourse(id, student_id, course_id)
				
				User question: "%s"
				
				Return only a valid SQL SELECT query based on the question.
				""".formatted(question);
		
		ChatResponse response = chatmodel.call(new Prompt(prompt));
		String sql = cleanSql(response.getResult().getOutput().getText());
		
		System.out.println("Generated SQL: " + sql);
		
		if (!sql.trim().toLowerCase().startsWith("select")) {
			throw new IllegalArgumentException("Only SELECT queries are allowed");
			
		}
		
		return executeQueryAndBuildHtml(sql);
	}
	
	private String executeQueryAndBuildHtml(String sql) {
		List<Map<String, Object>> rows = template.queryForList(sql);
		
		if (rows.isEmpty()) {
			return "<p>No results found.</p>";
			
		}
		
		StringBuilder html = new StringBuilder("<table border = '1><tr>");
		for (String column: rows.get(0).keySet()) {
			html.append("<th style = 'background-color: #007BFF; color: white;'>").append(column).append("/th");
			
		}
		html.append("</tr>");
		for (Map<String, Object> row: rows) {
			html.append("<tr style='backgroud-color: yellow; color: black;'>");
			for (Object value: row.values()) {
				html.append("<td>").append(value != null ? value.toString(): "").append("</td");
			}
			html.append("</tr>");
		}
		html.append("</table>");
		return html.toString();
	}

	private String cleanSql(String raw) {
		return raw.replaceAll("```sql", "")
				.replaceAll("```", "")
				.trim();
	}
	

}
