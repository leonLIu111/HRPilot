package com.miaopin.modules.ai.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.miaopin.common.enums.AiConclusionEnum;
import com.miaopin.common.enums.AiGradeEnum;
import com.miaopin.common.enums.RiskLevelEnum;
import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.job.entity.JobEntity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mock AI 评估报告内容生成器（Phase 8）。
 *
 * 设计要点：
 * - 严格遵守合规边界：不评价敏感属性、不输出绝对录用结论；
 * - 根据 grade + risk 派生 strengths / risks / tips，避免硬编码单一文案；
 * - 同一对 (candidateId, jobId) 派生结果稳定（由 seedRandom 触发）；
 * - 输出结构 = { strengths: [{title, detail}], risks: [...], tips: [String] }。
 */
public final class MockReportComposer {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private MockReportComposer() {}

    /** 雷达 6 维（与 data.sql / Phase 7 mock 一致）。 */
    public static final List<String> RADAR_DIMENSIONS = List.of(
            "经验匹配", "岗位技能", "数据分析能力", "团队管理", "业务理解", "文化匹配"
    );

    /** 根据 seed 生成雷达 6 维分数（0..100，加随机抖动但稳定）。 */
    public static Map<String, Integer> composeRadar(long seed) {
        Map<String, Integer> radar = new LinkedHashMap<>();
        for (int i = 0; i < RADAR_DIMENSIONS.size(); i++) {
            int v = (int) (60 + Math.floorMod(seed * 31L + i * 17L, 41));
            radar.put(RADAR_DIMENSIONS.get(i), v);
        }
        return radar;
    }

    /** 根据 grade/risk 派生结构化 strengths / risks / tips → JSON 字符串。 */
    public static String composeAnalysisJson(CandidateEntity candidate,
                                       JobEntity job,
                                       AiGradeEnum grade,
                                       AiConclusionEnum conclusion,
                                       RiskLevelEnum risk,
                                       long seed) {
        String candidateName = candidate != null ? candidate.getName() : "候选人";
        String jobName = job != null ? job.getName() : "目标岗位";

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("strengths", composeStrengths(grade, candidateName, jobName));
        root.put("risks", composeRisks(risk, candidateName, jobName));
        root.put("tips", composeTips(grade, risk, seed));
        try {
            return MAPPER.writeValueAsString(root);
        } catch (JsonProcessingException ex) {
            return "{\"strengths\":[],\"risks\":[],\"tips\":[]}";
        }
    }

    private static List<Map<String, String>> composeStrengths(AiGradeEnum grade,
                                                              String candidateName,
                                                              String jobName) {
        List<Map<String, String>> list = new ArrayList<>();
        switch (grade) {
            case A -> {
                list.add(item("核心经验高度匹配",
                        candidateName + " 在 " + jobName + " 关键模块有完整经验积累，技能路径与岗位要求契合。"));
                list.add(item("具备稳定输出能力",
                        "过往项目交付节奏稳定，能独立承担模块级工作并向上汇报。"));
                list.add(item("价值观与团队氛围契合",
                        "候选人在协作 / 主动反馈 / 学习意愿三方面表现良好。"));
            }
            case B -> {
                list.add(item("基础能力覆盖岗位要求",
                        candidateName + " 已在多数关键模块建立经验，符合 " + jobName + " 的核心预期。"));
                list.add(item("成长路径清晰",
                        "过往岗位晋升节奏平稳，具备继续承担更大职责的潜质。"));
            }
            case C -> {
                list.add(item("部分模块具备基础能力",
                        "在 " + jobName + " 的少数核心模块上具备入门级经验。"));
                list.add(item("学习意愿尚可",
                        "简历体现学习意愿，可作为后续培养的起点。"));
            }
            default -> {
                list.add(item("具备基础职业素养",
                        "简历结构完整，可作为初筛阶段参考材料。"));
            }
        }
        return list;
    }

    private static List<Map<String, String>> composeRisks(RiskLevelEnum risk,
                                                           String candidateName,
                                                           String jobName) {
        List<Map<String, String>> list = new ArrayList<>();
        switch (risk) {
            case HIGH -> {
                list.add(item("关键经验缺口较大",
                        candidateName + " 的核心经验年限与 " + jobName + " 要求存在明显差距，需重点核实项目细节。"));
                list.add(item("简历完整度待提升",
                        "部分模块信息偏简略，建议在面试阶段要求进一步补充。"));
                list.add(item("建议谨慎推进",
                        "建议安排行为面试验证关键能力是否真实到位。"));
            }
            case MID_HIGH -> {
                list.add(item("部分维度存在不确定性",
                        "经验与技能覆盖度中等，面试阶段需重点验证差距项。"));
                list.add(item("项目细节需要补充",
                        "简历对项目规模、复杂度、个人贡献描述偏少。"));
            }
            case MID -> {
                list.add(item("胜任模型部分维度需补强",
                        "建议在面试阶段针对性设计问题，覆盖弱项维度。"));
            }
            case LOW_MID -> {
                list.add(item("极个别维度待验证",
                        "整体匹配度较好，建议在面试中确认少数尚未体现的能力。"));
            }
            default -> {
                list.add(item("未见明显风险",
                        "简历与岗位要求整体契合，建议按常规面试节奏推进即可。"));
            }
        }
        return list;
    }

    private static List<String> composeTips(AiGradeEnum grade, RiskLevelEnum risk, long seed) {
        List<String> tips = new ArrayList<>();
        tips.add("面试开场用 5 分钟让候选人自我介绍，重点观察表达结构与重点提炼能力。");
        tips.add("围绕岗位关键模块设计 2-3 道行为面试题，验证简历中未展开的项目细节。");
        switch (grade) {
            case A, B -> tips.add("可邀请业务负责人一同面试，确认候选人是否能在团队节奏下高效协作。");
            case C -> tips.add("建议增加一轮跨模块业务理解题，验证候选人对岗位上下游的认知深度。");
            default -> tips.add("可在面试中明确岗位预期节奏与所需核心能力，给候选人充分表达空间。");
        }
        switch (risk) {
            case HIGH, MID_HIGH -> tips.add("设置 STAR 行为面试题复盘 1-2 个失败案例，验证候选人对自身差距的认知。");
            default -> tips.add("对候选人提及的关键成果，适度追问数据口径与个人贡献占比。");
        }
        if (tips.size() < 4) {
            tips.add("面试结尾留 5 分钟给候选人提问，观察其对岗位与团队的关注点。");
        }
        return tips;
    }

    private static Map<String, String> item(String title, String detail) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("title", title);
        m.put("detail", detail);
        return m;
    }
}