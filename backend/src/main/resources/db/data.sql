-- AI秒聘 初始化数据 (Phase 2A)
-- 5 岗位 / 8 候选人 / 3 简历 / 5 评估 / 5 面试 / 3 人才池 / 每岗位 3-5 AI 标签
-- 时间戳固定为 2026-06 各日，避免 NOW() 漂移

-- ============================================================
-- 1. 岗位 miaopin_job (id 1..5)
-- ============================================================
INSERT INTO miaopin_job
  (id, name, recruit_type, education, experience, category, salary_min, salary_max, salary_months,
   reason, level, is_key_position, hc_count, priority, status, work_type,
   location, department, demand_month, direct_leader, recruiter, hrbp_owner,
   start_date, description, requirement, created_at, updated_at, deleted)
VALUES
  (1, 'HRBP', 'SOCIAL_RECRUITMENT', '本科', '5-8年', 'HR', 25, 35, '13-14薪',
   '新增编制', 'P6', FALSE, 1, 'HIGH', 'IN_PROGRESS', 'FULL_TIME',
   '上海', '人力资源部', '2026-06', '张总', '李招聘', '陈HRBP',
   DATE '2026-06-30', '负责业务部门 HRBP 工作，覆盖招聘、绩效、员工关系。',
   '5 年以上 HRBP 经验，熟悉招聘 / 绩效 / 员工关系模块；本科及以上；具备组织诊断与变革推动能力。',
   TIMESTAMP '2026-06-01 09:00:00', TIMESTAMP '2026-06-01 09:00:00', FALSE),

  (2, '跨境电商运营', 'SOCIAL_RECRUITMENT', '本科', '3-5年', 'OPERATION', 18, 28, '13薪',
   '业务扩张', 'P5', FALSE, 2, 'MEDIUM', 'IN_PROGRESS', 'FULL_TIME',
   '深圳', '国际事业部', '2026-06', '王总', '赵招聘', '刘HRBP',
   DATE '2026-06-15', '负责北美站运营，店铺日常、活动策划、数据复盘。',
   '3 年以上跨境电商运营经验，熟悉 Amazon / Shopee / Temu 等平台；英语可作为工作语言。',
   TIMESTAMP '2026-06-02 09:00:00', TIMESTAMP '2026-06-02 09:00:00', FALSE),

  (3, '高级前端工程师', 'SOCIAL_RECRUITMENT', '本科', '5-10年', 'TECH', 35, 55, '15薪',
   '关键岗位补强', 'P7', TRUE, 1, 'HIGH', 'IN_PROGRESS', 'FULL_TIME',
   '杭州', '研发中心', '2026-06', '周总', '孙招聘', '吴HRBP',
   DATE '2026-06-20', '负责中后台架构升级，推动前端性能与工程化。',
   '5 年以上大型前端架构经验；精通 React / TypeScript；有性能优化与微前端实战。',
   TIMESTAMP '2026-06-03 09:00:00', TIMESTAMP '2026-06-03 09:00:00', FALSE),

  (4, '数据分析师', 'CAMPUS_RECRUITMENT', '硕士', '应届', 'TECH', 15, 22, '12薪',
   '应届校招', 'P4', FALSE, 3, 'LOW', 'IN_PROGRESS', 'FULL_TIME',
   '北京', '数据中台', '2026-06', '郑总', '钱招聘', '王HRBP',
   DATE '2026-07-01', '业务数据分析、报表自动化、A/B 实验设计。',
   '硕士及以上学历，统计 / 计算机 / 经济学相关专业；熟练 SQL / Python；可实习 6 个月以上。',
   TIMESTAMP '2026-06-04 09:00:00', TIMESTAMP '2026-06-04 09:00:00', FALSE),

  (5, '产品经理', 'SOCIAL_RECRUITMENT', '本科', '3-5年', 'PRODUCT', 22, 35, '14薪',
   '新业务线', 'P6', FALSE, 1, 'MEDIUM', 'DRAFT', 'FULL_TIME',
   '北京', '创新业务部', '2026-07', '李总', '陈招聘', '赵HRBP',
   DATE '2026-07-15', '负责 AI 招聘产品的需求规划与版本迭代。',
   '3 年以上 B 端 SaaS 产品经验；熟悉需求调研 / 原型设计 / 跨部门协作；AI 产品经验优先。',
   TIMESTAMP '2026-06-05 09:00:00', TIMESTAMP '2026-06-05 09:00:00', FALSE);

-- ============================================================
-- 2. 岗位 AI 标签 miaopin_job_ai_tag
-- ============================================================
INSERT INTO miaopin_job_ai_tag (job_id, group_type, tag_name, source, confidence, created_at, updated_at, deleted) VALUES
  (1, 'SKILL',      '招聘管理',     'AI', 0.92, TIMESTAMP '2026-06-01 09:30:00', TIMESTAMP '2026-06-01 09:30:00', FALSE),
  (1, 'SKILL',      '员工关系',     'AI', 0.88, TIMESTAMP '2026-06-01 09:30:00', TIMESTAMP '2026-06-01 09:30:00', FALSE),
  (1, 'SKILL',      '绩效管理',     'AI', 0.85, TIMESTAMP '2026-06-01 09:30:00', TIMESTAMP '2026-06-01 09:30:00', FALSE),
  (1, 'EXPERIENCE', '业务伙伴角色', 'AI', 0.90, TIMESTAMP '2026-06-01 09:30:00', TIMESTAMP '2026-06-01 09:30:00', FALSE),
  (1, 'EXPERIENCE', '组织变革管理', 'AI', 0.78, TIMESTAMP '2026-06-01 09:30:00', TIMESTAMP '2026-06-01 09:30:00', FALSE),
  (1, 'GENERAL',    '沟通协调',     'AI', 0.95, TIMESTAMP '2026-06-01 09:30:00', TIMESTAMP '2026-06-01 09:30:00', FALSE),
  (1, 'GENERAL',    '战略思维',     'AI', 0.82, TIMESTAMP '2026-06-01 09:30:00', TIMESTAMP '2026-06-01 09:30:00', FALSE),

  (2, 'SKILL',      '电商运营',     'AI', 0.94, TIMESTAMP '2026-06-02 09:30:00', TIMESTAMP '2026-06-02 09:30:00', FALSE),
  (2, 'SKILL',      '数据分析',     'AI', 0.80, TIMESTAMP '2026-06-02 09:30:00', TIMESTAMP '2026-06-02 09:30:00', FALSE),
  (2, 'EXPERIENCE', '海外市场',     'AI', 0.88, TIMESTAMP '2026-06-02 09:30:00', TIMESTAMP '2026-06-02 09:30:00', FALSE),
  (2, 'GENERAL',    '跨文化沟通',   'AI', 0.86, TIMESTAMP '2026-06-02 09:30:00', TIMESTAMP '2026-06-02 09:30:00', FALSE),

  (3, 'SKILL',      'React',        'AI', 0.96, TIMESTAMP '2026-06-03 09:30:00', TIMESTAMP '2026-06-03 09:30:00', FALSE),
  (3, 'SKILL',      'TypeScript',   'AI', 0.94, TIMESTAMP '2026-06-03 09:30:00', TIMESTAMP '2026-06-03 09:30:00', FALSE),
  (3, 'SKILL',      '性能优化',     'AI', 0.85, TIMESTAMP '2026-06-03 09:30:00', TIMESTAMP '2026-06-03 09:30:00', FALSE),
  (3, 'EXPERIENCE', '前端架构',     'AI', 0.90, TIMESTAMP '2026-06-03 09:30:00', TIMESTAMP '2026-06-03 09:30:00', FALSE),
  (3, 'GENERAL',    '工程化思维',   'AI', 0.88, TIMESTAMP '2026-06-03 09:30:00', TIMESTAMP '2026-06-03 09:30:00', FALSE),

  (4, 'SKILL',      'SQL',          'AI', 0.95, TIMESTAMP '2026-06-04 09:30:00', TIMESTAMP '2026-06-04 09:30:00', FALSE),
  (4, 'SKILL',      'Python',       'AI', 0.93, TIMESTAMP '2026-06-04 09:30:00', TIMESTAMP '2026-06-04 09:30:00', FALSE),
  (4, 'EXPERIENCE', '业务理解',     'AI', 0.87, TIMESTAMP '2026-06-04 09:30:00', TIMESTAMP '2026-06-04 09:30:00', FALSE),
  (4, 'GENERAL',    '逻辑思维',     'AI', 0.91, TIMESTAMP '2026-06-04 09:30:00', TIMESTAMP '2026-06-04 09:30:00', FALSE),

  (5, 'SKILL',      '用户调研',     'AI', 0.89, TIMESTAMP '2026-06-05 09:30:00', TIMESTAMP '2026-06-05 09:30:00', FALSE),
  (5, 'SKILL',      '原型设计',     'AI', 0.85, TIMESTAMP '2026-06-05 09:30:00', TIMESTAMP '2026-06-05 09:30:00', FALSE),
  (5, 'EXPERIENCE', '0-1 产品',     'AI', 0.82, TIMESTAMP '2026-06-05 09:30:00', TIMESTAMP '2026-06-05 09:30:00', FALSE),
  (5, 'GENERAL',    '项目管理',     'AI', 0.86, TIMESTAMP '2026-06-05 09:30:00', TIMESTAMP '2026-06-05 09:30:00', FALSE);

-- ============================================================
-- 3. 候选人 miaopin_candidate (id 1..8)
-- ============================================================
INSERT INTO miaopin_candidate
  (id, name, source, target_job_id, applied_job_name, resume_version,
   contact, interview_status, pool_status, grade, created_at, updated_at, deleted)
VALUES
  (1, '张三', 'BOSS',      1, 'HRBP',          1, 'zhangsan@example.com', 'TO_SCREEN',   'NOT_IN_POOL', NULL, TIMESTAMP '2026-06-10 10:00:00', TIMESTAMP '2026-06-10 10:00:00', FALSE),
  (2, '李四', 'ZHILIAN',   2, '跨境电商运营',   1, 'lisi@example.com',     'TO_EVALUATE', 'NOT_IN_POOL', NULL, TIMESTAMP '2026-06-11 10:00:00', TIMESTAMP '2026-06-11 10:00:00', FALSE),
  (3, '王五', 'LIEPIN',    3, '高级前端工程师', 1, 'wangwu@example.com',   'FIRST_ROUND', 'NOT_IN_POOL', 'B',  TIMESTAMP '2026-06-12 10:00:00', TIMESTAMP '2026-06-12 10:00:00', FALSE),
  (4, '赵六', 'IMPORT',    4, '数据分析师',     1, 'zhaoliu@example.com',   'EVALUATING',  'NOT_IN_POOL', 'C',  TIMESTAMP '2026-06-13 10:00:00', TIMESTAMP '2026-06-13 10:00:00', FALSE),
  (5, '钱七', 'BOSS',      5, '产品经理',       2, 'qianqi@example.com',    'OFFER',       'NOT_IN_POOL', 'A',  TIMESTAMP '2026-06-14 10:00:00', TIMESTAMP '2026-06-14 10:00:00', FALSE),
  (6, '孙八', 'AI_POOL',   2, '跨境电商运营',   1, 'sunba@example.com',    'ONBOARDED',   'IN_POOL',     'A',  TIMESTAMP '2026-06-15 10:00:00', TIMESTAMP '2026-06-15 10:00:00', FALSE),
  (7, '周九', 'BOSS',      1, 'HRBP',          2, 'zhoujiu@example.com',   'SECOND_ROUND','IN_POOL',     'B',  TIMESTAMP '2026-06-16 10:00:00', TIMESTAMP '2026-06-16 10:00:00', FALSE),
  (8, '吴十', 'ZHILIAN',   3, '高级前端工程师', 1, 'wushi@example.com',    'REJECTED',    'NOT_IN_POOL', 'D',  TIMESTAMP '2026-06-17 10:00:00', TIMESTAMP '2026-06-17 10:00:00', FALSE);

-- ============================================================
-- 4. 简历文件 miaopin_resume_file (id 1..3)
-- ============================================================
INSERT INTO miaopin_resume_file
  (id, candidate_id, file_name, file_path, file_size, file_type, parsed_text,
   upload_time, created_at, updated_at, deleted)
VALUES
  (1, 2, 'lisi_resume.pdf',  '/Users/dev/.miaopin/upload/lisi_resume.pdf',  320512, 'pdf',  '李四简历文本：跨境电商运营 4 年，熟悉 Amazon 与 Shopee 平台。',
   TIMESTAMP '2026-06-11 10:30:00', TIMESTAMP '2026-06-11 10:30:00', TIMESTAMP '2026-06-11 10:30:00', FALSE),
  (2, 3, 'wangwu_resume.pdf', '/Users/dev/.miaopin/upload/wangwu_resume.pdf', 480256, 'pdf',  '王五简历文本：高级前端 6 年，主导过 3 个中后台架构升级项目。',
   TIMESTAMP '2026-06-12 10:30:00', TIMESTAMP '2026-06-12 10:30:00', TIMESTAMP '2026-06-12 10:30:00', FALSE),
  (3, 7, 'zhoujiu_resume.docx','/Users/dev/.miaopin/upload/zhoujiu_resume.docx', 256000, 'docx','周九简历文本：HRBP 7 年，5000 人规模组织经验。',
   TIMESTAMP '2026-06-16 10:30:00', TIMESTAMP '2026-06-16 10:30:00', TIMESTAMP '2026-06-16 10:30:00', FALSE);

-- 关联 candidate.latest_resume_id
UPDATE miaopin_candidate SET latest_resume_id = 1 WHERE id = 2;
UPDATE miaopin_candidate SET latest_resume_id = 2 WHERE id = 3;
UPDATE miaopin_candidate SET latest_resume_id = 3 WHERE id = 7;
UPDATE miaopin_candidate SET resume_version = 2 WHERE id IN (5, 7);

-- ============================================================
-- 5. AI 评估报告 miaopin_ai_evaluation_report (id 1..5)
-- ============================================================
INSERT INTO miaopin_ai_evaluation_report
  (id, report_no, candidate_id, job_id, score, grade, conclusion,
   match_rate, resume_credibility, risk_level, radar_json, analysis_json,
   status, model_version, created_at, updated_at, deleted)
VALUES
  (1, 'REP-20260611-A12B3C', 1, 1, 78, 'B', 'RECOMMEND',
      78, 82, 'LOW',
      '{"经验匹配":75,"岗位技能":80,"数据分析能力":60,"团队管理":85,"业务理解":90,"文化匹配":78}',
      '[{"title":"经验匹配","detail":"5 年 HRBP 经验符合 5-8 年要求"},{"title":"技能覆盖","detail":"招聘、绩效、员工关系模块均有涉及"}]',
      'SUCCESS', 'mock-v1', TIMESTAMP '2026-06-11 11:00:00', TIMESTAMP '2026-06-11 11:00:00', FALSE),

  (2, 'REP-20260612-C34D5E', 2, 2, 85, 'A', 'STRONGLY_RECOMMEND',
      88, 90, 'LOW',
      '{"经验匹配":85,"岗位技能":90,"数据分析能力":80,"团队管理":70,"业务理解":95,"文化匹配":85}',
      '[{"title":"强匹配","detail":"4 年跨境电商经验完美对应岗位"},{"title":"技能扎实","detail":"Amazon 平台运营 + 数据分析双优"}]',
      'SUCCESS', 'mock-v1', TIMESTAMP '2026-06-12 11:00:00', TIMESTAMP '2026-06-12 11:00:00', FALSE),

  (3, 'REP-20260613-E56F7A', 3, 3, 72, 'B', 'RECOMMEND',
      74, 78, 'MID',
      '{"经验匹配":70,"岗位技能":85,"数据分析能力":50,"团队管理":60,"业务理解":65,"文化匹配":80}',
      '[{"title":"技能匹配","detail":"React + TypeScript 6 年经验"},{"title":"管理经验弱","detail":"未体现大型团队管理经历"}]',
      'SUCCESS', 'mock-v1', TIMESTAMP '2026-06-13 11:00:00', TIMESTAMP '2026-06-13 11:00:00', FALSE),

  (4, 'REP-20260617-78G9H0', 7, 1, 88, 'A', 'STRONGLY_RECOMMEND',
      90, 85, 'LOW',
      '{"经验匹配":95,"岗位技能":88,"数据分析能力":70,"团队管理":92,"业务理解":88,"文化匹配":90}',
      '[{"title":"极佳匹配","detail":"7 年 HRBP + 5000 人组织经验"},{"title":"价值观契合","detail":"业务伙伴意识与服务意识均强"}]',
      'SUCCESS', 'mock-v1', TIMESTAMP '2026-06-17 11:00:00', TIMESTAMP '2026-06-17 11:00:00', FALSE),

  (5, 'REP-20260618-90I1J2', 8, 3, 35, 'D', 'NOT_RECOMMEND',
      30, 45, 'HIGH',
      '{"经验匹配":20,"岗位技能":40,"数据分析能力":25,"团队管理":30,"业务理解":35,"文化匹配":50}',
      '[{"title":"经验严重不足","detail":"仅 2 年经验，要求 5-10 年"},{"title":"简历可信度低","detail":"项目细节模糊，时间线存疑"}]',
      'SUCCESS', 'mock-v1', TIMESTAMP '2026-06-18 11:00:00', TIMESTAMP '2026-06-18 11:00:00', FALSE);

-- 回填 candidate.grade
UPDATE miaopin_candidate SET grade = 'B' WHERE id = 1;
UPDATE miaopin_candidate SET grade = 'A' WHERE id = 2;

-- ============================================================
-- 6. 面试 miaopin_interview (id 1..5)
-- ============================================================
INSERT INTO miaopin_interview
  (id, candidate_id, job_id, round_code, interview_time, status,
   offer_join_date, entry_status, actual_join_date, interviewer,
   created_at, updated_at, deleted)
VALUES
  (1, 3, 3, 'FIRST_ROUND',  TIMESTAMP '2026-06-20 14:00:00', 'DONE',
      NULL, 'NOT_OFFERED', NULL, '周总',
      TIMESTAMP '2026-06-18 10:00:00', TIMESTAMP '2026-06-20 15:00:00', FALSE),

  (2, 5, 5, 'FIRST_ROUND',  TIMESTAMP '2026-06-19 10:00:00', 'DONE',
      DATE '2026-07-01', 'PENDING_JOIN', NULL, '李总',
      TIMESTAMP '2026-06-17 10:00:00', TIMESTAMP '2026-06-19 11:00:00', FALSE),

  (3, 6, 2, 'FIRST_ROUND',  TIMESTAMP '2026-06-12 14:00:00', 'DONE',
      DATE '2026-06-20', 'ONBOARDED', DATE '2026-06-20', '王总',
      TIMESTAMP '2026-06-10 10:00:00', TIMESTAMP '2026-06-20 09:00:00', FALSE),

  (4, 7, 1, 'FIRST_ROUND',  TIMESTAMP '2026-06-22 14:00:00', 'DONE',
      NULL, 'NOT_OFFERED', NULL, '张总',
      TIMESTAMP '2026-06-20 10:00:00', TIMESTAMP '2026-06-22 15:00:00', FALSE),

  (5, 7, 1, 'SECOND_ROUND', TIMESTAMP '2026-06-25 10:00:00', 'IN_PROGRESS',
      NULL, 'NOT_OFFERED', NULL, '陈HRBP',
      TIMESTAMP '2026-06-23 10:00:00', TIMESTAMP '2026-06-25 09:00:00', FALSE);

-- ============================================================
-- 7. 人才池 miaopin_talent_pool (id 1..3)
-- ============================================================
INSERT INTO miaopin_talent_pool
  (id, candidate_id, source, entered_at, remark, created_at, updated_at, deleted)
VALUES
  (1, 6, 'INTERVIEW', TIMESTAMP '2026-06-20 09:00:00', '入职跨境电商运营岗', TIMESTAMP '2026-06-20 09:00:00', TIMESTAMP '2026-06-20 09:00:00', FALSE),
  (2, 7, 'CANDIDATE', TIMESTAMP '2026-06-16 11:00:00', 'HRBP 备选人才',       TIMESTAMP '2026-06-16 11:00:00', TIMESTAMP '2026-06-16 11:00:00', FALSE),
  (3, 1, 'AI_POOL',   TIMESTAMP '2026-06-11 12:00:00', 'AI 评估入库备选',     TIMESTAMP '2026-06-11 12:00:00', TIMESTAMP '2026-06-11 12:00:00', FALSE);