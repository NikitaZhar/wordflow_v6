package com.wordflow.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wordflow.config.AppDefaults;

public class Progress {
	private int successCount;
	private LocalDateTime lastReviewTime;
	private int minsToRepeat;
	private boolean heavyWord = false;
	
	public Progress() {}
	
	public Progress(int interval) {
		this.successCount = 0;
		this.lastReviewTime = LocalDateTime.now();
		this.minsToRepeat = interval;
	}
	
	public Progress(int successCount, LocalDateTime lastReviewDate) {
		this.successCount = successCount;
		this.lastReviewTime = lastReviewDate;
	}
	
	public Progress(Progress otherProgress) {
		this.successCount = otherProgress.getSuccessCount();
		this.lastReviewTime = otherProgress.getLastReviewTime();
		this.minsToRepeat = otherProgress.getMinsToRepeat();
	}
	
	public LocalDateTime getLastReviewTime() {
		return lastReviewTime;
	}

	public void setLastReviewTime() {
		this.lastReviewTime = LocalDateTime.now();
	}

	public int getMinsToRepeat() {
		return minsToRepeat;
	}

	public int getSuccessCount() {
		return successCount;
	}

	public void setSuccessCount(int successCount) {
		this.successCount = successCount;
	}

	public void incSuccessCount() {
		successCount++;
	}
	
//	Слово не возвращается к этапу изучения, только уменьшается интервал повторения
	public void decSuccessCount() {
//		heavyWord - это переключатель, чтобы при снижении счетчик до 1, сделать период повторения = 15мин
		heavyWord = false;
		successCount = Math.max(1, successCount / 2);
		if(successCount == 1) heavyWord = true;
	}
	
	public int calculateIntervalMinutes(int progressCount) {
		double raw = AppDefaults.INTERVAL_K *
				Math.pow(progressCount + AppDefaults.INTERVAL_ALPHA, AppDefaults.INTERVAL_BETA);
		return (int) Math.max(
				AppDefaults.INTERVAL_MIN_INTERVAL,
				Math.min(AppDefaults.INTERVAL_MAX_INTERVAL, Math.round(raw))
				);
	}
	
	public void setIntervalToRepeat() {
		if(heavyWord) {
			this.minsToRepeat = calculateIntervalMinutes(0);
			heavyWord = false;
		}
		else this.minsToRepeat = calculateIntervalMinutes(successCount);
	}
	
	@JsonIgnore
	public boolean isNew() {
        return successCount == 0;
    }
	
	@JsonIgnore
	public boolean isDue() {
		if (isNew()) return false;
		long minsPassed = ChronoUnit.MINUTES.between(lastReviewTime, LocalDateTime.now());
		return minsPassed >= minsToRepeat;
    }
	
	@JsonIgnore
	public LocalDateTime getNextRepeatTime() {
	    if (isNew()) {
	        return null;
	    }
	    return lastReviewTime.plusMinutes(minsToRepeat);
	}

	@Override
	public String toString() {
		return "\n * Progress * " + "\nsuccessCount : " + successCount + 
				"\nlastReviewDate : " + lastReviewTime +
				"\nintervalToRepeat : " + minsToRepeat;
	}
	
	
}
