import { useEffect, useState } from 'react';
import { Alert, Button, Checkbox, Form, Input } from 'antd';
import {
  ArrowLeftOutlined,
  LockOutlined,
  SafetyCertificateOutlined,
  UserOutlined,
} from '@ant-design/icons';
import { motion } from 'framer-motion';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { ApiError, ApiErrorCode } from '@/api/types';
import { LoadingState } from '@/components/common/LoadingState';
import { useAuthStore } from '@/stores/authStore';
import styles from './LoginPage.module.css';

interface LoginValues {
  username: string;
  password: string;
  rememberMe: boolean;
}

interface LoginLocationState {
  from?: unknown;
}

function safeReturnPath(value: unknown): string {
  return typeof value === 'string' && value.startsWith('/app/')
    ? value
    : '/app/dashboard';
}

const CAPABILITIES = [
  ['01', '岗位结构化', '把模糊需求整理成可执行的招聘标准'],
  ['02', '人才智能评估', '让简历、岗位与面试建议形成一条线'],
  ['03', '招聘资产沉淀', '把每一次招聘判断留在自己的工作台'],
] as const;

export function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const status = useAuthStore((state) => state.status);
  const hydrate = useAuthStore((state) => state.hydrate);
  const signIn = useAuthStore((state) => state.signIn);
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);

  const locationState = location.state as LoginLocationState | null;
  const returnPath = safeReturnPath(locationState?.from);

  useEffect(() => {
    if (status === 'idle') {
      void hydrate();
    }
  }, [hydrate, status]);

  useEffect(() => {
    if (status === 'authenticated') {
      navigate(returnPath, { replace: true });
    }
  }, [navigate, returnPath, status]);

  const onFinish = async (values: LoginValues) => {
    setSubmitError(null);
    setSubmitting(true);
    try {
      await signIn(values);
      navigate(returnPath, { replace: true });
    } catch (error) {
      setSubmitError(
        error instanceof ApiError && error.code === ApiErrorCode.UNAUTHORIZED
          ? '账号或密码不正确'
          : '登录服务暂时不可用，请稍后重试',
      );
    } finally {
      setSubmitting(false);
    }
  };

  if (status === 'authenticated') {
    return <LoadingState fullscreen tip="正在进入工作台…" />;
  }

  const checkingSession = status === 'idle' || status === 'loading';

  return (
    <div className={styles.page}>
      <div className={styles.orbitOne} />
      <div className={styles.orbitTwo} />

      <div className={styles.topbar}>
        <Link to="/" className={styles.backLink}>
          <ArrowLeftOutlined />
          返回官网
        </Link>
        <span className={styles.topNote}>PERSONAL RECRUIT OS</span>
      </div>

      <main className={styles.shell}>
        <motion.section
          className={styles.story}
          initial={{ opacity: 0, x: -18 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.55, ease: [0.16, 1, 0.3, 1] }}
        >
          <div className={styles.brand}>
            <span className={styles.brandMark} aria-hidden="true">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
                <path d="M5 12L10 7V10H19V14H10V17L5 12Z" fill="currentColor" />
              </svg>
            </span>
            <span>AI 秒聘</span>
          </div>

          <div className={styles.eyebrow}>
            <span />
            一个人，也能拥有完整的招聘工作流
          </div>

          <h1 className={styles.headline}>
            让每次招聘判断，
            <em>更快，也更有依据。</em>
          </h1>

          <p className={styles.intro}>
            从岗位需求到人才沉淀，一套为个人招聘负责人准备的 AI 工作台。
            登录后继续管理你的岗位、候选人与面试节奏。
          </p>

          <div className={styles.capabilities}>
            {CAPABILITIES.map(([index, title, description]) => (
              <div className={styles.capability} key={index}>
                <span className={styles.capabilityIndex}>{index}</span>
                <div>
                  <strong>{title}</strong>
                  <p>{description}</p>
                </div>
              </div>
            ))}
          </div>
        </motion.section>

        <motion.section
          className={styles.card}
          initial={{ opacity: 0, y: 20, scale: 0.985 }}
          animate={{ opacity: 1, y: 0, scale: 1 }}
          transition={{ duration: 0.5, delay: 0.08, ease: [0.16, 1, 0.3, 1] }}
        >
          <div className={styles.cardAccent} />
          <div className={styles.cardHeader}>
            <div className={styles.securityIcon}>
              <SafetyCertificateOutlined />
            </div>
            <div>
              <span className={styles.cardKicker}>WELCOME BACK</span>
              <h2>登录个人工作台</h2>
            </div>
          </div>

          <p className={styles.cardDescription}>
            使用你配置的管理员账号继续。登录状态由服务端安全会话维护。
          </p>

          {status === 'error' && (
            <Alert
              className={styles.alert}
              type="warning"
              showIcon
              message="暂时无法连接登录服务"
              action={(
                <Button size="small" type="text" onClick={() => void hydrate()}>
                  重试
                </Button>
              )}
            />
          )}

          {submitError && (
            <Alert
              className={styles.alert}
              type="error"
              showIcon
              message={submitError}
              closable
              onClose={() => setSubmitError(null)}
            />
          )}

          <Form<LoginValues>
            layout="vertical"
            requiredMark={false}
            initialValues={{ rememberMe: true }}
            onFinish={onFinish}
            className={styles.form}
          >
            <Form.Item
              name="username"
              label="管理员账号"
              rules={[{ required: true, message: '请输入管理员账号' }]}
            >
              <Input
                size="large"
                prefix={<UserOutlined />}
                placeholder="请输入管理员账号"
                autoComplete="username"
                autoFocus
              />
            </Form.Item>

            <Form.Item
              name="password"
              label="登录密码"
              rules={[{ required: true, message: '请输入登录密码' }]}
            >
              <Input.Password
                size="large"
                prefix={<LockOutlined />}
                placeholder="请输入登录密码"
                autoComplete="current-password"
              />
            </Form.Item>

            <Form.Item name="rememberMe" valuePropName="checked" className={styles.rememberRow}>
              <Checkbox>7 天内保持登录</Checkbox>
            </Form.Item>

            <Button
              type="primary"
              htmlType="submit"
              size="large"
              block
              loading={submitting}
              disabled={checkingSession || status === 'error'}
              className={styles.submitButton}
            >
              {checkingSession ? '正在确认登录状态…' : '进入 AI 秒聘'}
            </Button>
          </Form>

          <div className={styles.securityNote}>
            <span className={styles.securityDot} />
            凭据仅提交到你的 AI 秒聘服务，不保存在浏览器本地
          </div>
        </motion.section>
      </main>

      <footer className={styles.footer}>
        <span>© 2026 PowerOnLabs</span>
        <span>个人版 · 安全会话登录</span>
      </footer>
    </div>
  );
}
