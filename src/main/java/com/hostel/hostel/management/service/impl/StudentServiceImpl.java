package com.hostel.hostel.management.service.impl;

import com.hostel.hostel.management.entity.Room;
import com.hostel.hostel.management.entity.Student;
import com.hostel.hostel.management.enums.ErrorCode;
import com.hostel.hostel.management.exceptions.AppException;
import com.hostel.hostel.management.repository.StudentRepository;
import com.hostel.hostel.management.service.StudentService;
import com.hostel.hostel.management.service.dto.StudentCreateDTO;
import com.hostel.hostel.management.service.dto.StudentResponseDTO;
import com.hostel.hostel.management.service.mapper.StudentMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final EntityLookup lookup;

    public StudentServiceImpl(StudentRepository studentRepository, EntityLookup lookup) {
        this.lookup = lookup;
        this.studentRepository = studentRepository;
    }

    @Override
    public StudentResponseDTO create(StudentCreateDTO studentCreateDTO){
        Student student= StudentMapper.toEntity(studentCreateDTO);
        Room room = lookup.room(studentCreateDTO.roomId());
        int occupied = room.getStudents() == null ? 0 : room.getStudents().size();
        if (occupied >= room.getCapacity()) {
            throw new IllegalStateException("Room " + room.getRoomNumber() + " is full (capacity " + room.getCapacity() + ")");
        }
        student.setRoom(room);
        Student saved=studentRepository.save(student);
        return StudentMapper.toResponse(saved);
    }

    @Override
    public StudentResponseDTO update(Long studentId,StudentCreateDTO studentCreateDTO){
        Student student=getStudentOrThrow(studentId);
        student.setDob(studentCreateDTO.dob());
        student.setPhone(studentCreateDTO.phone());
        student.setAge(studentCreateDTO.age());
        student.setFullName(studentCreateDTO.fullName());
        if (studentCreateDTO.roomId() != null) student.setRoom(lookup.room(studentCreateDTO.roomId()));
        Student saved=studentRepository.save(student);
        return StudentMapper.toResponse(saved);
    }


    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO getById(Long studentId){
        return StudentMapper.toResponse(getStudentOrThrow(studentId));
    }


    @Override
    public void delete(Long studentId){
        studentRepository.delete(getStudentOrThrow(studentId));
    }



    @Override
    @Transactional(readOnly = true)
    public List<StudentResponseDTO> getAll(Pageable pageable){
        return studentRepository.findAll(pageable)
                .getContent()
                .stream()
                .map(StudentMapper::toResponse)
                .collect(Collectors.toList());
    }

    private Student getStudentOrThrow(Long studentId){
        return studentRepository.findById(studentId)
                .orElseThrow(()->new AppException(ErrorCode.STUDENT_NOT_FOUND,"Student not found with id: "+studentId));
    }


}
