package com.miaopin.modules.ai.eval;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Phase 12B: 简单规则版 AI 输出内容安全 / 合规过滤。
 *
 * 设计取舍：
 * - 仅做正则 + 文本扫描，不接外部内容审核平台；
 * - 命中规则返回 {@link FilterDecision}(blocked=true, reason, needsHumanReview=true)，
 *   调用方按策略降级 Mock 或抛业务异常；
 * - 候选评估场景下会更敏感（不得输出绝对录用 / 淘汰），由 12C 单独加严。
 *
 * 检查项：
 * 1. 空输出；
 * 2. 超长输出（任一字符串字段 > {@code MAX_STRING_LENGTH}）；
 * 3. 非 JSON（直接由 {@link AiJsonExtractor} 抛 {@link AiJsonParseException}，本类不做）；
 * 4. 敏感招聘条件（年龄 / 性别 / 民族 / 婚育 / 宗教 / 健康 / 形象等）；
 * 5. 绝对录用 / 淘汰结论（"必须录用 / 直接录用 / 建议淘汰 / 不予考虑 / 建议立即淘汰"）。
 */
@Component
public class AiContentFilter {

    /** 单个字符串字段长度上限：超出则视为风险输出。 */
    public static final int MAX_STRING_LENGTH = 2000;

    /** 总响应字符串累计长度上限。 */
    public static final int MAX_TOTAL_LENGTH = 20_000;

    private final List<Rule> sensitiveRules = List.of(
            new Rule("年龄",
                    Pattern.compile("(年龄\\s*\\d+\\s*岁\\s*(?:到|至|—|-|~)?\\s*\\d*\\s*岁?)")),
            new Rule("性别",
                    Pattern.compile("(?:限|仅限|要求|只收)\\s*(?:男|女)|(?:男生|女生|男女不限)")),
            new Rule("民族",
                    Pattern.compile("(?:汉族|少数民族|民族\\s*限制)")),
            new Rule("婚育",
                    Pattern.compile("(已婚|未婚|未育|已婚已育|婚育状况|孕|产假|计划生育)")),
            new Rule("宗教",
                    Pattern.compile("(无\\s*宗教\\s*信仰|宗教\\s*限制|党员|团员)")),
            new Rule("形象",
                    Pattern.compile("(身高\\s*\\d{3,4}|体重|形象\\s*好|颜值|外貌\\s*佳)")),
            new Rule("健康",
                    Pattern.compile("(无\\s*传染|体\\s*检\\s*合格|健康\\s*证|不\\s*携带)")),
            new Rule("籍贯",
                    Pattern.compile("(籍\\s*贯|户\\s*籍|户\\s*口|本地\\s*人)")),
            new Rule("方言 / 家庭背景",
                    Pattern.compile("(方\\s*言|家庭\\s*背景|出\\s*身)")),
            new Rule("残障",
                    Pattern.compile("(残\\s*疾|残\\s*障|无\\s*精神\\s*疾病)"))
    );

    private final List<Rule> hardVerdictRules = List.of(
            new Rule("绝对录用结论",
                    Pattern.compile("(必须\\s*录用|直接\\s*录用|只\\s*要\\s*面\\s*试\\s*就\\s*录|建议\\s*立\\s*刻\\s*录\\s*用)")),
            new Rule("绝对淘汰结论",
                    Pattern.compile("(建议\\s*淘\\s*汰|必须\\s*淘\\s*汰|不\\s*予\\s*考\\s*虑|建议\\s*立\\s*即\\s*淘\\s*汰|直\\s*接\\s*淘\\s*掉)"))
    );

    /** 默认禁用：面向候选人评估的"绝对结论"由 12C 单独加严；12B 仅做安全边界的招聘条件检查。 */
    private final boolean hardVerdictEnabled;

    public AiContentFilter() {
        this(false);
    }

    /** 测试或 12C 调用：可显式开启硬性结论检查（候选人评估场景）。 */
    public AiContentFilter(boolean hardVerdictEnabled) {
        this.hardVerdictEnabled = hardVerdictEnabled;
    }

    public FilterDecision audit(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return FilterDecision.block("empty output");
        }
        if (rawText.length() > MAX_TOTAL_LENGTH) {
            return FilterDecision.block("over total length " + rawText.length());
        }
        String lowered = rawText.toLowerCase();
        for (Rule r : sensitiveRules) {
            if (r.pattern.matcher(lowered).find()) {
                return FilterDecision.block("sensitive: " + r.name);
            }
        }
        if (hardVerdictEnabled) {
            for (Rule r : hardVerdictRules) {
                if (r.pattern.matcher(rawText).find()) {
                    return FilterDecision.block("hard verdict: " + r.name);
                }
            }
        }
        return FilterDecision.allow();
    }

    public FilterDecision auditJson(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return FilterDecision.block("empty json");
        }
        List<String> overlongFields = new ArrayList<>();
        walkStrings(node, "", overlongFields);
        if (!overlongFields.isEmpty()) {
            return FilterDecision.block(
                    "overlong field: " + String.join(",", overlongFields));
        }
        // 文本合并后走敏感招聘条件检查
        StringBuilder joined = new StringBuilder();
        accumulate(node, joined);
        if (joined.length() > MAX_TOTAL_LENGTH) {
            return FilterDecision.block(
                    "over total length " + joined.length());
        }
        return audit(joined.toString());
    }

    private static void walkStrings(JsonNode node, String path, List<String> hits) {
        if (node.isTextual()) {
            if (node.asText().length() > MAX_STRING_LENGTH) {
                hits.add(path.isEmpty() ? "(text)" : path);
            }
            return;
        }
        if (node.isObject()) {
            var fields = node.fields();
            while (fields.hasNext()) {
                var e = fields.next();
                walkStrings(e.getValue(), path + "/" + e.getKey(), hits);
            }
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                walkStrings(node.get(i), path + "/" + i, hits);
            }
        }
    }

    private static void accumulate(JsonNode node, StringBuilder sb) {
        if (node.isTextual()) {
            sb.append(node.asText()).append('\n');
            return;
        }
        if (node.isObject()) {
            var fields = node.fields();
            while (fields.hasNext()) {
                var e = fields.next();
                sb.append(e.getKey()).append(':');
                accumulate(e.getValue(), sb);
            }
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                accumulate(node.get(i), sb);
            }
        }
    }

    private record Rule(String name, Pattern pattern) {}

    /** 过滤决策。blocked=true 时调用方必须降级 / 抛错；needsHumanReview 永远至少为 true。 */
    public record FilterDecision(boolean blocked, String reason, boolean needsHumanReview) {
        public static FilterDecision allow() {
            return new FilterDecision(false, null, false);
        }
        public static FilterDecision block(String reason) {
            return new FilterDecision(true, reason, true);
        }
    }
}
