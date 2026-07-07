package com.miaopin.modules.ai.dto;

import java.math.BigDecimal;

public record AiTagResp(
        String type,         // SKILL / EXPERIENCE / GENERAL
        String name,
        BigDecimal confidence
) {}
