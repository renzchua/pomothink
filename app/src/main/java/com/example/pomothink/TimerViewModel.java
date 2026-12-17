package com.example.pomothink;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import android.os.CountDownTimer;

public class TimerViewModel extends ViewModel {
    private CountDownTimer countDownTimer;
    private MutableLiveData<Long> remainingTime = new MutableLiveData<>(25 * 60 * 1000L);  // Remaining time in milliseconds
    private MutableLiveData<String> timerText = new MutableLiveData<>("25:00");
    private MutableLiveData<String> setIndicatorText = new MutableLiveData<>("Set 1");
    private MutableLiveData<String> activityIndicatorText = new MutableLiveData<>("Let's Work!");
    private MutableLiveData<Boolean> isRunning = new MutableLiveData<>(false);
    private MutableLiveData<Integer> progress = new MutableLiveData<>(0);

    private int cycleCount = 0;  // Tracks completed work sessions
    private final long workDuration = 25 * 60 * 1000;  // 25 minutes
    private final long shortBreakDuration = 5 * 60 * 1000;  // 5 minutes
    private final long longBreakDuration = 15 * 60 * 1000;  // 15 minutes

    // LiveData getters
    public LiveData<String> getTimerText() { return timerText; }
    public LiveData<String> getSetIndicatorText() { return setIndicatorText; }
    public LiveData<String> getActivityIndicatorText() { return activityIndicatorText; }
    public LiveData<Boolean> getIsRunning() { return isRunning; }
    public LiveData<Integer> getProgress() { return progress; }

    public void startTimer() {
        if (isRunning.getValue() != null && isRunning.getValue()) return; // Prevent multiple timers

        startCountdown(workDuration, workDuration, "Let's Work!");
        activityIndicatorText.setValue("Let's Work!");
        setIndicatorText.setValue("Set " + (cycleCount + 1));  // Update set indicator
    }

    private void startCountdown(long duration, long totalDuration, String activity) {
        countDownTimer = new CountDownTimer(duration, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingTime.setValue(millisUntilFinished);
                int minutes = (int) (millisUntilFinished / 1000) / 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;
                timerText.setValue(String.format("%02d:%02d", minutes, seconds));
                updateProgress(millisUntilFinished, totalDuration);
            }

            @Override
            public void onFinish() {
                isRunning.setValue(false);
                remainingTime.setValue(0L);

                if (activity.equals("Let's Work!")) {
                    cycleCount++;
                    if (cycleCount % 4 == 0) {
                        startLongBreak();
                    } else {
                        startShortBreak();
                    }
                } else {
                    startTimer();  // After a break, return to work session
                }
            }
        }.start();
        isRunning.setValue(true);
    }

    public void stopAndResetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isRunning.setValue(false);
        remainingTime.setValue(workDuration);
        timerText.setValue("25:00");
        setIndicatorText.setValue("Set 1");
        activityIndicatorText.setValue("Let's Work!");
        progress.setValue(0);
        cycleCount = 0;
    }

    private void startShortBreak() {
        activityIndicatorText.setValue("Short Break");
        startCountdown(shortBreakDuration, shortBreakDuration, "Short Break");
    }

    private void startLongBreak() {
        activityIndicatorText.setValue("Long Break");
        startCountdown(longBreakDuration, longBreakDuration, "Long Break");
        cycleCount = 0;  // Reset after a long break
    }

    private void updateProgress(long millisUntilFinished, long totalDuration) {
        int progressValue = (int) ((totalDuration - millisUntilFinished) * 100 / totalDuration);
        progress.setValue(progressValue);
    }
}
