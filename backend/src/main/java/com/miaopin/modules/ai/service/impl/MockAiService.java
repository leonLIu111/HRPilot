package com.miaopin.modules.ai.service.impl;

import com.miaopin.modules.ai.dto.AiTagResp;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionReq;
import com.miaopin.modules.ai.dto.AnalyzeDescriptionResp;
import com.miaopin.modules.ai.dto.FillFormReq;
import com.miaopin.modules.ai.dto.FillFormResp;
import com.miaopin.modules.ai.service.AiService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Phase 12A 更新：保留 Phase 6 全部业务逻辑；加 {@code @ConditionalOnProperty} 控制 Bean 装载。
 *
 * 策略（Phase 6）：
 * - 关键词字典（HRBP / Java 后端 / 产品经理 / UI 设计师 / 数据分析师 / 跨境电商 等），
 *   按字典返回对应的 category + recruitmentType + tags。
 * - 输入文本越短，confidence 越低（但仍返回结果，不直接失败）。
 * - 未来切真实 AI 时，只换本类实现，调用方零改动。
 *
 * Phase 12A 行为：
 * - 当 miaopin.ai.provider=mock（默认 / 未配置 / 不匹配 deepseek 时）装载本 Bean；
 * - 与 {@link DeepSeekAiService} 通过 {@code @ConditionalOnProperty} 互斥，
 *   保证容器中只会有一个 AiService Bean；
 * - 业务逻辑本身一行未改，保持原行为不变。
 */
@Service
@ConditionalOnProperty(prefix = "miaopin.ai", name = "provider",
        havingValue = "mock", matchIfMissing = true)
public class MockAiService implements AiService {

    /** 关键词 → 关键词字典 */
    private record KeywordEntry(
            String title,
            String category,        // JobCategoryEnum code
            String recruitmentType, // RecruitTypeEnum code
            List<String> skillTags,
            List<String> experienceTags,
            List<String> generalTags
    ) {}

    private static final Map<String, KeywordEntry> KEYWORDS = new LinkedHashMap<>();
    static {
        KEYWORDS.put("hrbp", new KeywordEntry(
                "HRBP",
                "HR",
                "SOCIAL_RECRUITMENT",
                List.of("员工关系", "招聘管理", "绩效管理", "组织发展", "薪酬福利"),
                List.of("3-5 年 HRBP 经验", "业务部门 BP 经验", "组织变革管理"),
                List.of("跨部门沟通", "战略思维", "服务意识")
        ));
        KEYWORDS.put("java", new KeywordEntry(
                "Java 后端工程师",
                "TECH",
                "SOCIAL_RECRUITMENT",
                List.of("Java", "Spring Boot", "MySQL", "Redis", "消息队列"),
                List.of("3-5 年后端经验", "微服务架构", "高并发"),
                List.of("问题解决", "工程化思维", "团队协作")
        ));
        KEYWORDS.put("后端", new KeywordEntry(
                "Java 后端工程师",
                "TECH",
                "SOCIAL_RECRUITMENT",
                List.of("Java", "Spring Boot", "MySQL", "Redis"),
                List.of("3-5 年后端经验", "微服务架构"),
                List.of("问题解决", "工程化思维")
        ));
        KEYWORDS.put("产品", new KeywordEntry(
                "产品经理",
                "PRODUCT",
                "SOCIAL_RECRUITMENT",
                List.of("需求调研", "竞品分析", "原型设计", "数据分析"),
                List.of("0-1 产品", "B 端 SaaS 经验"),
                List.of("沟通协调", "用户视角", "项目管理")
        ));
        KEYWORDS.put("ui", new KeywordEntry(
                "UI 设计师",
                "DESIGN",
                "SOCIAL_RECRUITMENT",
                List.of("Figma", "设计系统", "视觉规范", "交互原型"),
                List.of("3 年以上 UI 经验", "B 端项目经验"),
                List.of("审美能力", "协作沟通")
        ));
        KEYWORDS.put("设计", new KeywordEntry(
                "UI 设计师",
                "DESIGN",
                "SOCIAL_RECRUITMENT",
                List.of("Figma", "设计系统", "视觉规范"),
                List.of("3 年以上设计经验"),
                List.of("审美能力", "协作沟通")
        ));
        KEYWORDS.put("数据", new KeywordEntry(
                "数据分析师",
                "TECH",
                "SOCIAL_RECRUITMENT",
                List.of("SQL", "Python", "Tableau", "统计学"),
                List.of("业务分析经验", "A/B 实验"),
                List.of("逻辑思维", "业务理解")
        ));
        KEYWORDS.put("跨境", new KeywordEntry(
                "跨境电商运营",
                "OPERATION",
                "SOCIAL_RECRUITMENT",
                List.of("Amazon", "Shopee", "数据分析", "SEO"),
                List.of("跨境电商运营", "海外市场经验"),
                List.of("跨文化沟通", "抗压能力")
        ));
        KEYWORDS.put("市场", new KeywordEntry(
                "市场专员",
                "MARKETING",
                "SOCIAL_RECRUITMENT",
                List.of("品牌策划", "内容运营", "数据分析"),
                List.of("2 年以上市场经验"),
                List.of("沟通能力", "创新思维")
        ));
        KEYWORDS.put("销售", new KeywordEntry(
                "销售经理",
                "SALES",
                "SOCIAL_RECRUITMENT",
                List.of("客户开发", "商务谈判", "CRM"),
                List.of("3 年以上销售经验"),
                List.of("抗压能力", "结果导向")
        ));
        KEYWORDS.put("前端", new KeywordEntry(
                "前端工程师",
                "TECH",
                "SOCIAL_RECRUITMENT",
                List.of("React", "TypeScript", "Webpack", "性能优化"),
                List.of("3 年以上前端经验"),
                List.of("工程化思维", "协作沟通")
        ));
        KEYWORDS.put("校招", new KeywordEntry(
                "校招岗位",
                "TECH",
                "CAMPUS_RECRUITMENT",
                List.of("基础知识", "学习能力"),
                List.of("应届或一年内经验"),
                List.of("沟通表达", "团队协作")
        ));
        KEYWORDS.put("实习", new KeywordEntry(
                "实习生",
                "TECH",
                "INTERNSHIP",
                List.of("基础知识", "学习能力"),
                List.of("在读学生"),
                List.of("沟通表达", "主动性")
        ));
    }

    @Override
    public AnalyzeDescriptionResp analyzeDescription(AnalyzeDescriptionReq request) {
        String text = request.getRequirementText() == null ? "" : request.getRequirementText().trim();
        String lower = text.toLowerCase(Locale.ROOT);

        KeywordEntry hit = null;
        for (Map.Entry<String, KeywordEntry> e : KEYWORDS.entrySet()) {
            if (lower.contains(e.getKey())) {
                hit = e.getValue();
                break;
            }
        }
        // fallback: 通用 fallback
        if (hit == null) {
            hit = new KeywordEntry(
                    "通用岗位",
                    "OTHER",
                    "SOCIAL_RECRUITMENT",
                    List.of("沟通协调", "执行力"),
                    List.of("相关行业经验"),
                    List.of("主动性", "学习能力")
            );
        }

        // 命中 keyword 长度 / 文本长度 决定 confidence
        double base = text.length() < 10 ? 0.55
                : text.length() < 30 ? 0.70
                : text.length() < 80 ? 0.82
                : 0.90;
        BigDecimal confidence = BigDecimal.valueOf(base).setScale(2, RoundingMode.HALF_UP);

        List<AiTagResp> tags = new ArrayList<>();
        tags.addAll(mapTags("SKILL", hit.skillTags(), base));
        tags.addAll(mapTags("EXPERIENCE", hit.experienceTags(), base));
        tags.addAll(mapTags("GENERAL", hit.generalTags(), base));

        return new AnalyzeDescriptionResp(
                hit.title(),
                hit.category(),
                hit.recruitmentType(),
                "DRAFT",
                confidence,
                tags
        );
    }

    @Override
    public FillFormResp fillForm(FillFormReq request) {
        AnalyzeDescriptionReq aReq = new AnalyzeDescriptionReq();
        aReq.setRequirementText(request.getRequirementText());
        AnalyzeDescriptionResp analysis = analyzeDescription(aReq);

        // 合并用户选中标签（如有）
        List<AiTagResp> tags = analysis.tags();
        if (request.getSelectedTags() != null && !request.getSelectedTags().isEmpty()) {
            // 用户选中的覆盖 Mock 同名标签的 confidence
            Map<String, AiTagResp> byName = new LinkedHashMap<>();
            for (AiTagResp t : tags) byName.put(t.type() + "|" + t.name(), t);
            for (AiTagResp u : request.getSelectedTags()) {
                byName.put(u.type() + "|" + u.name(), u);
            }
            tags = new ArrayList<>(byName.values());
        }

        String title = analysis.suggestedTitle();
        String desc = buildResponsibilities(title);
        String req = buildQualifications(title);

        return new FillFormResp(
                title,
                analysis.jobCategory(),
                analysis.recruitmentType(),
                analysis.defaultStatus(),
                "人力资源部",         // 默认部门占位，前端可改
                1,
                20, 40,
                desc,
                req,
                tags
        );
    }

    /* ---------- helpers ---------- */

    private List<AiTagResp> mapTags(String type, List<String> names, double base) {
        List<AiTagResp> out = new ArrayList<>();
        int i = 0;
        for (String n : names) {
            double c = Math.min(0.98, Math.max(0.55, base + (0.08 - i * 0.02)));
            out.add(new AiTagResp(type, n, BigDecimal.valueOf(c).setScale(2, RoundingMode.HALF_UP)));
            i++;
        }
        return out;
    }

    private String buildResponsibilities(String title) {
        return "1. 负责 " + title + " 相关的日常工作推进与落地；\n"
                + "2. 与业务方保持紧密沟通，理解需求并转化为可执行方案；\n"
                + "3. 主动发现问题、提出改进建议并推动落地；\n"
                + "4. 持续关注行业动态，对业务方向输出专业建议。";
    }

    private String buildQualifications(String title) {
        return "1. 与岗位方向一致的工作或项目经验；\n"
                + "2. 良好的沟通协调能力与团队合作意识；\n"
                + "3. 自驱力强，目标导向，能够独立推动事项落地；\n"
                + "4. 接受 " + LocalDate.now().getYear() + " 年度的最新业务变化。";
    }
}
