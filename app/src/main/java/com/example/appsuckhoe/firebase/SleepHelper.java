package com.example.appsuckhoe.firebase;

import android.util.Log;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class SleepHelper {

    // Hàm tính toán giờ đi ngủ dựa trên thời gian thức dậy mong muốn
    public static List<String> suggestSleepTimes(int wakeHour, int wakeMinute) {
        List<String> sleepTimes = new ArrayList<>();
        int cycleMinutes = 90; // Một chu kỳ giấc ngủ là 90 phút

        Calendar calendar = Calendar.getInstance();

        // Tính giờ đi ngủ từ giờ thức dậy mong muốn
        for (int cycles = 7; cycles >= 4; cycles--) { // Gợi ý từ 7 đến 4 chu kỳ (9h đến 6h)
            calendar.set(Calendar.HOUR_OF_DAY, wakeHour);
            calendar.set(Calendar.MINUTE, wakeMinute);
            calendar.set(Calendar.SECOND, 0);

            calendar.add(Calendar.MINUTE, -cycles * cycleMinutes);
            int sleepHour = calendar.get(Calendar.HOUR_OF_DAY);
            int sleepMin = calendar.get(Calendar.MINUTE);

            // Chuyển đổi giờ và phút sang định dạng yêu cầu
            String sleepTime = String.format("%02d:%02d", sleepHour, sleepMin);

            // Thêm gợi ý giờ đi ngủ vào danh sách với chú thích về số giờ ngủ
            String sleepSuggestion = sleepTime + " (" + (cycles * 1.5) + " tiếng ngủ)";
            sleepTimes.add(sleepSuggestion);
        }

        // Hiển thị kết quả (có thể dùng ListView, RecyclerView hoặc đơn giản Log để kiểm tra)
        for (String time : sleepTimes) {
            Log.d("SleepHelper", "Gợi ý giờ đi ngủ: " + time);
        }

        return sleepTimes;
    }
}
