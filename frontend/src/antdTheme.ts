/**
 * Ant Design 主题配置。
 * 与 src/styles/tokens.css 双源同值：CSS 用于业务组件，TS 用于 AntD 内部组件。
 * 视觉方向：editorial SaaS / light premium（PLAN §11，Phase 11 精修）。
 */

import type { ThemeConfig } from 'antd';

export const antdTheme: ThemeConfig = {
  cssVar: true,
  hashed: false,
  token: {
    colorPrimary:        '#1B7F5C',
    colorPrimaryHover:   '#136749',
    colorPrimaryActive:  '#0E4F39',
    colorPrimaryBg:      '#ECFDF5',
    colorPrimaryBgHover: '#D1FAE5',
    colorPrimaryBorder:  '#A7F3D0',
    colorPrimaryText:    '#136749',

    colorSuccess: '#1B7F5C',
    colorWarning: '#C58A26',
    colorError:   '#B04343',
    colorInfo:    '#2563EB',

    colorBgLayout:        '#F6F8F7',
    colorBgContainer:     '#FFFFFF',
    colorBgElevated:      '#FBFCFB',
    colorBgSpotlight:     '#F1F5F2',
    colorBorder:          '#E5EBE7',
    colorBorderSecondary: '#EFF3F0',

    colorText:            '#0F172A',
    colorTextHeading:     '#0F172A',
    colorTextSecondary:   '#475569',
    colorTextTertiary:    '#94A3B8',
    colorTextDescription: '#475569',
    colorTextPlaceholder: '#94A3B8',

    borderRadius:   12,
    borderRadiusSM: 8,
    borderRadiusLG: 16,
    borderRadiusXS: 4,

    fontFamily: "'Inter', 'PingFang SC', -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Helvetica Neue', sans-serif",
    fontSize:   14,
    fontSizeSM: 12,
    fontSizeLG: 16,
    fontSizeXL: 18,
    fontSizeHeading1: 30,
    fontSizeHeading2: 22,
    fontSizeHeading3: 17,
    lineHeight: 1.55,
    lineHeightHeading1: 1.2,
    lineHeightHeading2: 1.3,
    lineHeightHeading3: 1.4,

    motionDurationFast: '120ms',
    motionDurationMid:  '200ms',
    motionDurationSlow: '320ms',
    motionEaseOut:      'cubic-bezier(.16, 1, .3, 1)',
    motionEaseInOut:    'cubic-bezier(.65, 0, .35, 1)',

    boxShadow:          '0 1px 2px rgba(15,23,42,.04), 0 6px 20px rgba(15,23,42,.05)',
    boxShadowSecondary: '0 1px 2px rgba(15,23,42,.04)',
    boxShadowTertiary:  '0 1px 2px rgba(15,23,42,.04)',

    controlHeight:    36,
    controlHeightSM:  28,
    controlHeightLG:  44,

    wireframe: true,
  },
  components: {
    Button: {
      borderRadius: 10,
      controlHeight: 36,
      controlHeightSM: 28,
      controlHeightLG: 44,
      paddingContentHorizontal: 18,
      fontWeight: 500,
      primaryShadow: '0 4px 12px rgba(27,127,92,.22)',
      defaultShadow: 'none',
      dangerShadow: 'none',
      defaultBg: '#FFFFFF',
      defaultBorderColor: '#E5EBE7',
      defaultHoverBorderColor: '#1B7F5C',
      defaultHoverColor: '#1B7F5C',
    },
    Card: {
      borderRadiusLG: 16,
      paddingLG: 24,
      headerBg: 'transparent',
      headerFontSize: 16,
      headerFontSizeSM: 14,
      headerHeight: 56,
      headerHeightSM: 48,
    },
    Layout: {
      headerBg: '#FFFFFF',
      siderBg: '#FFFFFF',
      bodyBg: '#F6F8F7',
      headerHeight: 64,
      headerPadding: '0 32px',
    },
    Menu: {
      itemBg: 'transparent',
      itemSelectedBg: '#ECFDF5',
      itemSelectedColor: '#136749',
      itemHoverBg: '#F0FDF4',
      itemHoverColor: '#136749',
      itemBorderRadius: 10,
      itemMarginInline: 12,
      itemMarginBlock: 4,
      itemHeight: 42,
      iconSize: 17,
      iconMarginInlineEnd: 12,
      fontSize: 14,
    },
    Table: {
      headerBg: 'transparent',
      headerColor: '#94A3B8',
      headerSplitColor: 'transparent',
      borderColor: '#EFF3F0',
      rowHoverBg: '#F6F8F7',
      cellPaddingBlock: 14,
      cellPaddingInline: 16,
      headerSortActiveBg: '#ECFDF5',
      headerSortHoverBg: '#F0FDF4',
      headerBorderRadius: 12,
      fontSize: 14,
      rowSelectedBg: '#ECFDF5',
      rowSelectedHoverBg: '#D1FAE5',
    },
    Input: {
      borderRadius: 10,
      controlHeight: 36,
      paddingBlock: 8,
      paddingInline: 12,
      activeShadow: '0 0 0 4px rgba(27,127,92,.10)',
      hoverBorderColor: '#A7F3D0',
    },
    Select: {
      borderRadius: 10,
      controlHeight: 36,
    },
    DatePicker: {
      borderRadius: 10,
      controlHeight: 36,
    },
    Tag: {
      defaultBg: '#F1F5F2',
      defaultColor: '#475569',
      borderRadiusSM: 999,
      lineHeight: 1.5,
      lineHeightSM: 1.5,
    },
    Modal: {
      borderRadiusLG: 20,
      paddingContentHorizontalLG: 28,
    },
    Drawer: {
      paddingLG: 28,
    },
    Form: {
      labelColor: '#475569',
      labelFontSize: 13,
      verticalLabelPadding: '0 0 6px',
    },
    Tooltip: {
      borderRadius: 8,
      colorBgSpotlight: '#0F172A',
      colorTextLightSolid: '#F8FAF9',
    },
    Empty: {
      colorTextDescription: '#94A3B8',
    },
    Spin: {
      colorPrimary: '#1B7F5C',
    },
    Skeleton: {
      gradientFromColor: '#F1F5F2',
      gradientToColor: '#EFF3F0',
    },
    Tabs: {
      itemSelectedColor: '#136749',
      itemHoverColor: '#136749',
      inkBarColor: '#1B7F5C',
      titleFontSize: 14,
    },
    Pagination: {
      itemActiveBg: '#ECFDF5',
      itemBg: '#FFFFFF',
    },
    Slider: {
      handleColor: '#1B7F5C',
      trackBg: '#1B7F5C',
      trackHoverBg: '#136749',
    },
    Switch: {
      handleBg: '#FFFFFF',
    },
  },
};