package com.mniprince.voicereport;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface PosApiService {
    @GET("api/reports/voice")
    Call<VoiceReportResponse> getVoiceReport(
            @Query("period") String period,
            @Query("from") String from,
            @Query("to") String to
    );
}
