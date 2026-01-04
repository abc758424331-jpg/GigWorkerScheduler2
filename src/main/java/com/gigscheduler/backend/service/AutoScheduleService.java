package com.gigscheduler.backend.service;

import com.gigscheduler.backend.dto.AutoScheduleRequest;
import com.gigscheduler.backend.dto.ScheduleConfirmRequest;
import com.gigscheduler.backend.entity.Shift;
import com.gigscheduler.backend.entity.User;
import com.gigscheduler.backend.mapper.ShiftMapper;
import com.gigscheduler.backend.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AutoScheduleService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ShiftMapper shiftMapper;

    // 1. 【预览模式】(这段逻辑不变，还是负责算分推荐)
    public List<Map<String, Object>> previewSchedule(AutoScheduleRequest request) {
        List<User> allWorkers = userMapper.findAll().stream()
                .filter(u -> "WORKER".equals(u.getRole()))
                .collect(Collectors.toList());

        Map<User, Integer> scores = new HashMap<>();

        for (User worker : allWorkers) {
            // 查冲突
            int conflicts = shiftMapper.countConflict(
                    worker.getId(), request.getTargetDate(),
                    request.getStartTime(), request.getEndTime()
            );
            if (conflicts > 0) continue;

            // 算分
            int score = 100;
            boolean isMorning = request.getStartTime().isBefore(LocalTime.of(14, 0));
            String pref = worker.getPreference();

            if (isMorning) {
                if ("MORNING".equals(pref)) score += 20;
                if ("NIGHT".equals(pref)) score -= 30;
            } else {
                if ("NIGHT".equals(pref)) score += 20;
                if ("MORNING".equals(pref)) score -= 30;
            }
            score += new Random().nextInt(5);
            scores.put(worker, score);
        }

        List<User> bestCandidates = new ArrayList<>(scores.keySet());
        bestCandidates.sort((u1, u2) -> scores.get(u2) - scores.get(u1));

        List<Map<String, Object>> result = new ArrayList<>();
        int limit = Math.min(request.getNeedCount(), bestCandidates.size());

        for (int i = 0; i < limit; i++) {
            User u = bestCandidates.get(i);
            Map<String, Object> map = new HashMap<>();
            map.put("userId", u.getId());
            map.put("realName", u.getRealName());
            map.put("role", u.getRole());
            map.put("preference", u.getPreference());
            map.put("score", scores.get(u));
            result.add(map);
        }
        return result;
    }

    // 2. 【确认执行】(逻辑升级！支持每个条目单独的时间和人选)
    @Transactional
    public void confirmSchedule(ScheduleConfirmRequest request) {
        // 现在遍历的是 items (详细清单)，而不是简单的 userId 列表
        for (ScheduleConfirmRequest.ConfirmItem item : request.getItems()) {
            Shift newShift = new Shift();

            // 使用清单里指定的人 (哪怕店长换人了，这里收到的就是新人的ID)
            newShift.setUserId(item.getUserId());

            // 使用清单里指定的时间 (店长微调过的时间)
            newShift.setStartTime(item.getStartTime());
            newShift.setEndTime(item.getEndTime());

            // 日期通常是统一的
            newShift.setWorkDate(request.getTargetDate());

            newShift.setStatus("PUBLISHED");

            shiftMapper.insert(newShift);
        }
    }
}