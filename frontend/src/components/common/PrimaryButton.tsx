import { Button } from 'antd';
import type { ButtonProps } from 'antd';
import { forwardRef } from 'react';

/**
 * PrimaryButton · 主按钮
 * AntD Button type="primary" 的语义封装，应用 brand token；
 * 业务页面统一用 <PrimaryButton> 而不是直接 <Button type="primary">
 */
export const PrimaryButton = forwardRef<HTMLButtonElement, ButtonProps>(function PrimaryButton(
  { type = 'primary', size = 'middle', ...rest },
  ref,
) {
  return <Button ref={ref} type={type} size={size} {...rest} />;
});
