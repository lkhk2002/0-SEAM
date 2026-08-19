package com.seam.service;

import com.seam.entity.TimelineTask;
import com.seam.exception.ApiException;
import com.seam.repository.TimelineTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TimelineService {

    private final TimelineTaskRepository repo;

    public TimelineService(TimelineTaskRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<TimelineTask> getTimeline(String userId) {
        return repo.findByUserIdOrderByPriorityAsc(userId);
    }

    @Transactional
    public TimelineTask updateTaskStatus(Long taskId, TimelineTask.Status status) {
        TimelineTask task = repo.findById(taskId)
                .orElseThrow(() -> new ApiException("작업 정보를 찾을 수 없습니다."));

        task.setStatus(status);
        if (status == TimelineTask.Status.DONE) {
            task.setCompletedAt(OffsetDateTime.now());
        }

        TimelineTask saved = repo.save(task);
        recalculateForUser(task.getUserId());
        return saved;
    }

    @Transactional
    public void recalculateForUser(String userId) {
        List<TimelineTask> tasks = repo.findByUserIdOrderByPriorityAsc(userId);
        Map<Long, TimelineTask> taskMap = new HashMap<>();
        for (TimelineTask task : tasks) {
            taskMap.put(task.getTaskId(), task);
        }

        Map<String, Integer> baseOffset = Map.of(
                "REGISTER_RESIDENCE", 7,
                "OPEN_BANK_ACCOUNT", 5,
                "GET_ARC", 14,
                "GET_SIM", 3
        );

        for (TimelineTask task : tasks) {
            LocalDate recommended = LocalDate.now();
            int offset = baseOffset.getOrDefault(task.getTaskType(), 1);
            recommended = recommended.plusDays(offset);

            if (task.getPrerequisiteTaskIds() != null && !task.getPrerequisiteTaskIds().isEmpty()) {
                LocalDate maxDate = recommended;
                for (Long prerequisiteId : task.getPrerequisiteTaskIds()) {
                    TimelineTask prerequisite = taskMap.get(prerequisiteId);
                    if (prerequisite != null && prerequisite.getRecommendedDate() != null) {
                        LocalDate candidate = prerequisite.getRecommendedDate().plusDays(1);
                        if (candidate.isAfter(maxDate)) {
                            maxDate = candidate;
                        }
                    }
                }
                recommended = maxDate;
            }

            task.setRecommendedDate(recommended);
            repo.save(task);
        }
    }

    @Transactional
    public TimelineTask createTask(TimelineTask task) {
        TimelineTask saved = repo.save(task);
        recalculateForUser(task.getUserId());
        return saved;
    }
}