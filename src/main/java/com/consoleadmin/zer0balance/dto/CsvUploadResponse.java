package com.consoleadmin.zer0balance.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CsvUploadResponse {
    private int savedCount;
    private int anomalyCount;
    private int skippedCount;
}
