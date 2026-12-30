package com.tripmate.service;

import com.tripmate.entity.ActivityLog;
import com.tripmate.entity.AppUser;
import com.tripmate.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;

@Service
public class ActivityService {
    private final ActivityLogRepository logs;

    public ActivityService(ActivityLogRepository logs) {
        this.logs = logs;
    }

    public void log(AppUser user, String action, String detail) {
        String actor = user == null ? "Guest" : user.getName();
        logs.save(new ActivityLog(user, actor, action, detail));
    }

    public void log(String actorName, String action, String detail) {
        logs.save(new ActivityLog(null, actorName == null ? "Guest" : actorName, action, detail));
    }
}
