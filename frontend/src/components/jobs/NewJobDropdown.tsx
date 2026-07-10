import { Dropdown, Button } from 'antd';
import { DownOutlined, PlusOutlined, ThunderboltOutlined, FileTextOutlined, UserOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import type { MenuProps } from 'antd';

interface NewJobDropdownProps {
  onManualCreate: () => void;
}

export function NewJobDropdown({ onManualCreate }: NewJobDropdownProps) {
  const navigate = useNavigate();

  const items: MenuProps['items'] = [
    {
      key: 'manual',
      icon: <UserOutlined />,
      label: '手动创建',
    },
    {
      key: 'ai',
      icon: <ThunderboltOutlined />,
      label: 'AI 创建',
    },
    {
      type: 'divider',
    },
    {
      key: 'template',
      icon: <FileTextOutlined />,
      label: '模板导入（后续支持）',
      disabled: true,
    },
  ];

  const onClick: MenuProps['onClick'] = ({ key, domEvent }) => {
    domEvent?.stopPropagation();
    if (key === 'manual') {
      onManualCreate();
      return;
    }
    if (key === 'ai') navigate('/app/jobs/create-ai');
  };

  return (
    <Dropdown menu={{ items, onClick }} trigger={['click']} placement="bottomRight">
      <Button type="primary" icon={<PlusOutlined />}>
        新建岗位 <DownOutlined style={{ fontSize: 10, marginLeft: 2 }} />
      </Button>
    </Dropdown>
  );
}
