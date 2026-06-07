package com.routing.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.routing.dto.AiTutorRequest;
import com.routing.dto.AlgorithmResult;
import com.routing.dto.AlgorithmStep;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * AI Tutor — hỗ trợ 4 provider:
 *   gemini    → Google Gemini 2.0 Flash  (free, 15 RPM, không cần credit card) ← KHUYÊN DÙNG
 *   groq      → Groq Llama               (free, nhanh, không cần credit card)
 *   cerebras  → Cerebras Llama           (free, 1M token/ngày, không cần credit card)
 *   claude    → Anthropic Claude         (có phí sau free trial)
 *
 * Cấu hình application.properties:
 *   ai.provider=gemini
 *   gemini.api.key=${GEMINI_API_KEY:}
 */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiTutorController {

    @Value("${ai.provider:gemini}")
    private String provider;

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    @Value("${groq.api.key:}")
    private String groqApiKey;

    @Value("${cerebras.api.key:}")
    private String cerebrasApiKey;

    @Value("${anthropic.api.key:}")
    private String anthropicApiKey;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/explain")
    public ResponseEntity<Map<String, String>> explain(@RequestBody AiTutorRequest request) {
        String apiKey = getActiveApiKey();
        if (apiKey.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                    "error", "Chưa cấu hình API key cho provider '" + provider + "'. " +
                            "Thêm vào application.properties: " + provider + ".api.key=..."
            ));
        }
        try {
            String prompt = buildPrompt(request);
            String explanation = switch (provider.toLowerCase()) {
                case "gemini"   -> callGemini(prompt);
                case "groq"     -> callOpenAiCompat(
                        "https://api.groq.com/openai/v1/chat/completions",
                        "llama-3.3-70b-versatile", groqApiKey, prompt);
                case "cerebras" -> callOpenAiCompat(
                        "https://api.cerebras.ai/v1/chat/completions",
                        "llama-4-scout-17b-16e-instruct", cerebrasApiKey, prompt);
                case "claude"   -> callClaude(prompt);
                default         -> throw new IllegalStateException("Provider không hợp lệ: " + provider);
            };
            return ResponseEntity.ok(Map.of("explanation", explanation, "provider", provider));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Lỗi gọi AI (" + provider + "): " + e.getMessage()));
        }
    }

    @GetMapping("/provider")
    public ResponseEntity<Map<String, String>> getProvider() {
        return ResponseEntity.ok(Map.of(
                "provider", provider,
                "configured", String.valueOf(!getActiveApiKey().isBlank())
        ));
    }

    // ── Prompt ───────────────────────────────────────────────────────────────

    private String buildPrompt(AiTutorRequest request) {
        AlgorithmResult result = request.getAlgorithmResult();
        StringBuilder sb = new StringBuilder();
        sb.append("Bạn là AI Tutor chuyên giải thích thuật toán đồ thị bằng tiếng Việt, ngắn gọn và dễ hiểu.\n\n");
        sb.append("## Kết quả vừa chạy:\n");
        sb.append("- Thuật toán: ").append(result.getAlgorithmName()).append("\n");
        sb.append("- Từ node ").append(result.getStartNode()).append(" đến node ").append(result.getEndNode()).append("\n");
        sb.append("- Đường đi ngắn nhất: ").append(result.getShortestPath()).append("\n");
        sb.append("- Chi phí: ").append(result.getPathCost()).append("\n");
        sb.append("- Số bước: ").append(result.getSteps().size()).append("\n");
        sb.append("- Thời gian: ").append(result.getExecutionTimeMs()).append("ms\n\n");
        sb.append("## Các bước chính:\n");
        List<AlgorithmStep> steps = result.getSteps();
        int limit = Math.min(steps.size(), 6);
        for (int i = 0; i < limit; i++)
            sb.append("Bước ").append(steps.get(i).getStepNumber()).append(": ").append(steps.get(i).getDescription()).append("\n");
        if (steps.size() > limit)
            sb.append("... (còn ").append(steps.size() - limit).append(" bước nữa)\n");
        sb.append("\n## Câu hỏi:\n");
        sb.append(request.getUserQuestion() != null && !request.getUserQuestion().isBlank()
                ? request.getUserQuestion() : "Giải thích tổng quan và tại sao đây là đường đi tối ưu?");
        sb.append("\n\nTrả lời 3-5 câu, dễ hiểu cho sinh viên.");
        return sb.toString();
    }

    // ── API callers ───────────────────────────────────────────────────────────

    private String callGemini(String prompt) throws Exception {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + geminiApiKey;
        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
                "generationConfig", Map.of("maxOutputTokens", 512, "temperature", 0.7)
        );
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST,
                new HttpEntity<>(objectMapper.writeValueAsString(body), headers), Map.class);
        List<Map<String, Object>> candidates = (List<Map<String, Object>>) resp.getBody().get("candidates");
        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
        return (String) parts.get(0).get("text");
    }

    /** Groq & Cerebras dùng OpenAI-compatible format */
    private String callOpenAiCompat(String url, String model, String apiKey, String prompt) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("max_tokens", 512);
        body.put("messages", List.of(Map.of("role", "user", "content", prompt)));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST,
                new HttpEntity<>(objectMapper.writeValueAsString(body), headers), Map.class);
        List<Map<String, Object>> choices = (List<Map<String, Object>>) resp.getBody().get("choices");
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return (String) message.get("content");
    }

    private String callClaude(String prompt) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", "claude-sonnet-4-20250514");
        body.put("max_tokens", 512);
        body.put("messages", List.of(Map.of("role", "user", "content", prompt)));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", anthropicApiKey);
        headers.set("anthropic-version", "2023-06-01");
        ResponseEntity<Map> resp = restTemplate.exchange("https://api.anthropic.com/v1/messages", HttpMethod.POST,
                new HttpEntity<>(objectMapper.writeValueAsString(body), headers), Map.class);
        List<Map<String, Object>> content = (List<Map<String, Object>>) resp.getBody().get("content");
        return (String) content.get(0).get("text");
    }

    private String getActiveApiKey() {
        return switch (provider.toLowerCase()) {
            case "gemini"   -> geminiApiKey    != null ? geminiApiKey    : "";
            case "groq"     -> groqApiKey      != null ? groqApiKey      : "";
            case "cerebras" -> cerebrasApiKey  != null ? cerebrasApiKey  : "";
            case "claude"   -> anthropicApiKey != null ? anthropicApiKey : "";
            default         -> "";
        };
    }
}
