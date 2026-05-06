package com.student.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 成绩录入请求DTO
 */
@Data
public class ScoreRequest {
    private BigDecimal score;
}
