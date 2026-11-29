package com.tecsup.edu.pe.innovationarea.modules.reports.domain.model;

import java.util.List;

public record ReportData(ReportType type, String title, String metric, long total, List<ReportBucket> buckets,
                         ReportFilter filters, MentorReportCharts mentorCharts) {

    public ReportData(ReportType type, List<ReportBucket> buckets, ReportFilter filters) {
        this(type, type.title(), type.metric(), buckets.stream().mapToLong(ReportBucket::count).sum(),
                List.copyOf(buckets), filters, null);
    }
    public ReportData withMentorCharts(MentorReportCharts charts) {
        return new ReportData(type, title, metric, total, buckets, filters, charts);
    }
}
