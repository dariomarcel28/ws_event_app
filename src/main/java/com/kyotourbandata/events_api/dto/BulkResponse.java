package com.kyotourbandata.events_api.dto;

import java.util.List;

public record BulkResponse(
        int created,
        int updated,
        int linked,
        int skipped,
        int errors,
        List<BulkResultItem> items
) {}
