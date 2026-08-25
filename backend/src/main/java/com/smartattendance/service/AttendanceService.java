package com.smartattendance.service;

import com.smartattendance.dto.AttendanceRecordDTO;
import com.smartattendance.dto.AttendanceScanRequest;
import com.smartattendance.dto.AttendanceScanResponse;

import java.util.List;

public interface AttendanceService {
    AttendanceScanResponse scan(AttendanceScanRequest request);
    List<AttendanceRecordDTO> getToday();
    List<AttendanceRecordDTO> getByStudentCode(String studentId);
    List<AttendanceRecordDTO> getHistory();
}
