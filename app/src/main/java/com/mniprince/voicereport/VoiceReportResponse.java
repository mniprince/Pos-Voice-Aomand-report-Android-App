package com.mniprince.voicereport;


public class VoiceReportResponse {
    public boolean status;
    public String period;
    public String from;
    public String to;
    public Summary summary;

    public static class Summary {
        public int orders;
        public double qty;
        public double sales;
        public double discount;
        public double returns;
        public double net_sales;
        public double profit;
        public double net_profit;
    }
}
