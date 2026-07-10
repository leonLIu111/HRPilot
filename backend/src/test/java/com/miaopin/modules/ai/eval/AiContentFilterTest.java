package com.miaopin.modules.ai.eval;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 12B: AiContentFilter 规则版单测。
 */
class AiContentFilterTest {

    private final AiContentFilter filter = new AiContentFilter();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    @DisplayName("年龄敏感词被 block")
    void blocks_age_pattern() throws Exception {
        JsonNode node = mapper.readTree("""
                {"jobTitle":"测试","requirements":["年龄 25-35 岁，5 年 HR 经验"]}""");
        AiContentFilter.FilterDecision d = filter.auditJson(node);
        assertThat(d.blocked()).isTrue();
        assertThat(d.reason()).contains("年龄");
    }

    @Test
    @DisplayName("性别敏感词被 block")
    void blocks_gender_pattern() throws Exception {
        JsonNode node = mapper.readTree("""
                {"jobTitle":"测试","requirements":["仅限女生"]}""");
        AiContentFilter.FilterDecision d = filter.auditJson(node);
        assertThat(d.blocked()).isTrue();
        assertThat(d.reason()).contains("性别");
    }

    @Test
    @DisplayName("超长字段被 block")
    void blocks_overlong_string() throws Exception {
        StringBuilder huge = new StringBuilder();
        for (int i = 0; i < 3000; i++) huge.append('中');
        JsonNode node = mapper.readTree(
                "{\"jobTitle\":\"测试\",\"requirements\":[\"" + huge + "\"]}");
        AiContentFilter.FilterDecision d = filter.auditJson(node);
        assertThat(d.blocked()).isTrue();
        assertThat(d.reason()).contains("overlong");
    }

    @Test
    @DisplayName("正常 JD 不被 block")
    void allows_normal_jd() throws Exception {
        JsonNode node = mapper.readTree("""
                {"jobTitle":"HRBP","jobCategory":"HR",
                 "requirements":["3 年以上 HR 经验","擅长员工关系"]}""");
        AiContentFilter.FilterDecision d = filter.auditJson(node);
        assertThat(d.blocked()).isFalse();
    }

    @Test
    @DisplayName("12B 默认不启用硬性结论过滤器；评估场景 12C 单独启用")
    void hard_verdict_off_by_default() {
        AiContentFilter.FilterDecision d = filter.audit(
                "候选人李四必须录用，建议立即发 offer");
        assertThat(d.blocked()).isFalse();
    }
}
