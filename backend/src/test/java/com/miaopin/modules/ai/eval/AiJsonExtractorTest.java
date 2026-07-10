package com.miaopin.modules.ai.eval;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Phase 12B: AiJsonExtractor 单测。覆盖 4 条核心路径。
 */
class AiJsonExtractorTest {

    private final AiJsonExtractor extractor = new AiJsonExtractor(new ObjectMapper());

    @Test
    @DisplayName("合法 JSON 主体能正确解析")
    void parses_plain_json() {
        JsonNode node = extractor.extractAndParse(
                "{\"jobTitle\":\"HRBP\",\"jobCategory\":\"HR\"}");
        assertThat(node.get("jobTitle").asText()).isEqualTo("HRBP");
        assertThat(node.get("jobCategory").asText()).isEqualTo("HR");
    }

    @Test
    @DisplayName("深思考 R1 输出里的 <think>...</think> 段会被剥离")
    void strips_think_block() {
        String r1 = """
                <think>
                用户让我做一个分析，先按规矩输出。
                </think>
                ```json
                {"jobTitle":"HRBP","jobCategory":"HR"}
                """;
        JsonNode node = extractor.extractAndParse(r1);
        assertThat(node.get("jobTitle").asText()).isEqualTo("HRBP");
    }

    @Test
    @DisplayName("围栏 ```json...``` + 前后多余文本都能被截取")
    void strips_markdown_fence() {
        String fenced = "以下是结果：\n```json\n"
                + "{\"jobTitle\":\"HRBP\",\"jobCategory\":\"HR\"}\n```\n以上结束";
        JsonNode node = extractor.extractAndParse(fenced);
        assertThat(node.get("jobCategory").asText()).isEqualTo("HR");
    }

    @Test
    @DisplayName("纯空输出抛 AiJsonParseException")
    void empty_throws() {
        assertThatThrownBy(() -> extractor.extractAndParse("   "))
                .isInstanceOf(AiJsonParseException.class);
    }

    @Test
    @DisplayName("无花括号主体抛 AiJsonParseException")
    void no_body_throws() {
        assertThatThrownBy(() -> extractor.extractAndParse("only explanation text"))
                .isInstanceOf(AiJsonParseException.class);
    }
}
