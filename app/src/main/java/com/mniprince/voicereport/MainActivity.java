package com.mniprince.voicereport;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.util.Pair;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String BASE_URL = "https://sale.ruposhibanglafashion.com/";
    private static final String WHATSAPP_URL = "https://wa.me/MonirulIslamPrince";

    private TextView tvTranscript;
    private TextView tvReportCardTitle;
    private TextView tvTotalSales;
    private TextView tvTotalOrders;
    private TextView tvItemSold;
    private TextView tvProfit;
    private TextView tvResult;
    private TextView tvStatusText;

    private Button btnChipToday;
    private Button btnChipYesterday;
    private Button btnChipLast7Days;
    private Button btnChipLastMonth;
    private Button btnChipLastYear;
    private Button btnChipCustomDate;

    private TextToSpeech tts;
    private PosApiService apiService;

    private final ActivityResultLauncher<Intent> voiceLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData()
                            .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty()) {
                        String spoken = matches.get(0);
                        tvTranscript.setText(spoken);
                        updateChipSelection(null);
                        processVoiceCommand(spoken);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View mainRoot = findViewById(R.id.mainRoot);
        if (mainRoot != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainRoot, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(v.getPaddingLeft(), systemBars.top, v.getPaddingRight(), systemBars.bottom);
                return insets;
            });
        }

        ImageButton btnHeaderWhatsApp = findViewById(R.id.btnHeaderWhatsApp);
        ImageButton btnHeaderHelp = findViewById(R.id.btnHeaderHelp);

        tvTranscript = findViewById(R.id.tvTranscript);
        tvReportCardTitle = findViewById(R.id.tvReportCardTitle);
        tvTotalSales = findViewById(R.id.tvTotalSales);
        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvItemSold = findViewById(R.id.tvItemSold);
        tvProfit = findViewById(R.id.tvProfit);
        tvResult = findViewById(R.id.tvResult);
        tvStatusText = findViewById(R.id.tvStatusText);

        btnChipToday = findViewById(R.id.btnChipToday);
        btnChipYesterday = findViewById(R.id.btnChipYesterday);
        btnChipLast7Days = findViewById(R.id.btnChipLast7Days);
        btnChipLastMonth = findViewById(R.id.btnChipLastMonth);
        btnChipLastYear = findViewById(R.id.btnChipLastYear);
        btnChipCustomDate = findViewById(R.id.btnChipCustomDate);

        View btnSpeakMic = findViewById(R.id.btnSpeakMic);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(PosApiService.class);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
            }
        });

        btnHeaderWhatsApp.setOnClickListener(v -> openWhatsApp());
        btnHeaderHelp.setOnClickListener(v -> showVoiceGuideDialog());
        btnSpeakMic.setOnClickListener(v -> launchVoicePrompt());

        btnChipToday.setOnClickListener(v -> {
            updateChipSelection(btnChipToday);
            tvTranscript.setText("Today's sales");
            processVoiceCommand("hi prime pos, show todays sales report");
        });

        btnChipYesterday.setOnClickListener(v -> {
            updateChipSelection(btnChipYesterday);
            tvTranscript.setText("Yesterday's sales");
            processVoiceCommand("hi prime pos, show yestaerdays sales report");
        });

        btnChipLast7Days.setOnClickListener(v -> {
            updateChipSelection(btnChipLast7Days);
            tvTranscript.setText("Last 7 days sales");
            processVoiceCommand("hi prime pos, show last 7 days sales report");
        });

        btnChipLastMonth.setOnClickListener(v -> {
            updateChipSelection(btnChipLastMonth);
            tvTranscript.setText("Last month's sales");
            processVoiceCommand("hi prime pos, show last month sales report");
        });

        btnChipLastYear.setOnClickListener(v -> {
            updateChipSelection(btnChipLastYear);
            tvTranscript.setText("Last year's sales");
            processVoiceCommand("hi prime pos, show last year sales report");
        });

        btnChipCustomDate.setOnClickListener(v -> showDatePickerChooser());

        // Load today's sales report on app start
        processVoiceCommand("hi prime pos, show todays sales report");
    }

    private void showDatePickerChooser() {
        String[] options = {"Single Date", "Date Range (Two Dates)"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Select Date Type")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openSingleDatePicker();
                    } else {
                        openDateRangePicker();
                    }
                })
                .show();
    }

    private void openSingleDatePicker() {
        MaterialDatePicker<Long> datePicker =
                MaterialDatePicker.Builder.datePicker()
                        .setTitleText("Select Single Date")
                        .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null) {
                LocalDate selectedDate = Instant.ofEpochMilli(selection).atZone(ZoneId.of("UTC")).toLocalDate();
                String dateStr = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE);

                tvTranscript.setText("Date: " + dateStr);
                updateChipSelection(btnChipCustomDate);

                ReportQueryParser.QueryParams params = new ReportQueryParser.QueryParams("daily", dateStr, dateStr, true, true);
                fetchReport(params);
            }
        });
        datePicker.show(getSupportFragmentManager(), "SINGLE_DATE_PICKER");
    }

    private void openDateRangePicker() {
        MaterialDatePicker<Pair<Long, Long>> dateRangePicker =
                MaterialDatePicker.Builder.dateRangePicker()
                        .setTitleText("Select Date Range")
                        .build();

        dateRangePicker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null && selection.first != null && selection.second != null) {
                LocalDate startDate = Instant.ofEpochMilli(selection.first).atZone(ZoneId.of("UTC")).toLocalDate();
                LocalDate endDate = Instant.ofEpochMilli(selection.second).atZone(ZoneId.of("UTC")).toLocalDate();
                DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;

                String fromStr = startDate.format(fmt);
                String toStr = endDate.format(fmt);

                tvTranscript.setText(fromStr + " to " + toStr);
                updateChipSelection(btnChipCustomDate);

                ReportQueryParser.QueryParams params = new ReportQueryParser.QueryParams("daily", fromStr, toStr, true, true);
                fetchReport(params);
            }
        });
        dateRangePicker.show(getSupportFragmentManager(), "DATE_RANGE_PICKER");
    }

    private void updateChipSelection(Button selectedChip) {
        Button[] chips = new Button[]{btnChipToday, btnChipYesterday, btnChipLast7Days, btnChipLastMonth, btnChipLastYear, btnChipCustomDate};
        for (Button chip : chips) {
            if (chip == selectedChip) {
                chip.setBackgroundResource(R.drawable.bg_chip_selected);
                chip.setTextColor(0xFF0D9488);
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_unselected);
                chip.setTextColor(0xFF475569);
            }
        }
    }

    private void showVoiceGuideDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Voice Command Examples")
                .setMessage(R.string.default_result_guide)
                .setPositiveButton("Got it", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void openWhatsApp() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(WHATSAPP_URL));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Could not open WhatsApp link", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchVoicePrompt() {
        try {
            if (tvStatusText != null) tvStatusText.setText("Listening...");
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask for POS report (e.g., 'Hi Prime POS, show today's sales report and profit')");
            voiceLauncher.launch(intent);
        } catch (Exception e) {
            if (tvStatusText != null) tvStatusText.setText("Ready to listen");
            speakAndShow("Speech recognition service is not available on this device.");
        }
    }

    private void processVoiceCommand(String spokenText) {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse(spokenText);

        if (!params.isSupported) {
            speakAndShow(params.unsupportedMessage);
            return;
        }

        fetchReport(params);
    }

    private void fetchReport(ReportQueryParser.QueryParams params) {
        if (tvStatusText != null) tvStatusText.setText("Fetching report...");

        apiService.getVoiceReport(params.period, params.from, params.to)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<VoiceReportResponse> call, @NonNull Response<VoiceReportResponse> response) {
                        if (tvStatusText != null) tvStatusText.setText("Ready to listen");

                        if (!response.isSuccessful() || response.body() == null || !response.body().status) {
                            speakAndShow("Could not load the report from Prime POS.");
                            return;
                        }

                        VoiceReportResponse data = response.body();

                        // Update Report Card UI Metrics
                        tvTotalSales.setText("৳ " + formatCurrency(data.summary.net_sales));
                        tvTotalOrders.setText(formatNumber(data.summary.orders));
                        tvItemSold.setText(formatNumber(data.summary.qty));
                        tvProfit.setText("৳ " + formatCurrency(data.summary.net_profit));

                        String dateInfo;
                        if (data.from != null && data.to != null && !data.from.equals(data.to)) {
                            dateInfo = "from " + data.from + " to " + data.to;
                            tvReportCardTitle.setText("Report (" + data.from + " to " + data.to + ")");
                        } else if (data.from != null) {
                            dateInfo = "for " + data.from;
                            tvReportCardTitle.setText("Report (" + data.from + ")");
                        } else {
                            dateInfo = "for " + params.period.replace("-", " ");
                            tvReportCardTitle.setText("Report (" + params.period.replace("-", " ") + ")");
                        }

                        String qtyStr = formatNumber(data.summary.qty);
                        String itemsText = data.summary.qty == 1 ? "sold item" : "sold items";
                        String ordersText = data.summary.orders == 1 ? "order" : "orders";
                        String orderInfo = data.summary.orders + " " + ordersText + " with " + qtyStr + " " + itemsText;

                        String message = "Report " + dateInfo + ": Total sales is " + formatCurrency(data.summary.net_sales)
                                + " Taka across " + orderInfo + ". Net profit is " + formatCurrency(data.summary.net_profit) + " Taka.";

                        speakAndShow(message);
                    }

                    @Override
                    public void onFailure(@NonNull Call<VoiceReportResponse> call, @NonNull Throwable t) {
                        if (tvStatusText != null) tvStatusText.setText("Ready to listen");
                        speakAndShow("Network error connecting to Prime POS.");
                    }
                });
    }

    private String formatCurrency(double num) {
        long rounded = Math.round(num);
        if (Math.abs(num - rounded) < 0.001) {
            return String.format(Locale.US, "%,d", rounded);
        } else {
            return String.format(Locale.US, "%,.2f", num);
        }
    }

    private String formatNumber(double num) {
        if (num == (long) num) {
            return String.format(Locale.US, "%d", (long) num);
        } else {
            return String.format(Locale.US, "%.2f", num);
        }
    }

    private void speakAndShow(String message) {
        if (tvResult != null) tvResult.setText(message);
        if (tts != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "prime_pos_report");
            } else {
                tts.speak(message, TextToSpeech.QUEUE_FLUSH, null);
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
