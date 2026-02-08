package model.service;

import mapper.StudentMapper;
import model.dto.StudentCreateDto;
import model.dto.StudentResponseDto;
import model.dto.StudentUpdateDto;
import model.entities.Student;
import model.repository.StudentRepository;

import java.util.List;

public class StudentServiceImpl
        implements StudentService{
    private final StudentRepository studentRepository
            = new StudentRepository();
    private StudentMapper studentMapper = new StudentMapper();
    @Override
    public StudentResponseDto createStudent(StudentCreateDto studentCreateDto) {
        // must map studentCreateDto to student object
        Student student = studentMapper.mapFromStudentCreateDtoToStudent(
                studentCreateDto
        );
        Student savedStudent = studentRepository.save(student);
        if(savedStudent == null){
            return null;
        }
        return studentMapper.mapFromStudentToStudentResponseDto(
                savedStudent
        );
    }

    @Override
    public String deleteStudentByUuid(String uuid) {
        Student student = studentRepository.findByUuid(uuid);
        if(student == null){
            return "Student not found";
        }
        int rowAffected = studentRepository.delete(student);
        if(rowAffected > 0){
            return "Student deleted successfully";
        }
        return "Delete student failed";
    }

    @Override
    public StudentResponseDto updateStudentByUuid(String uuid,
                                                  StudentUpdateDto studentUpdateDto) {
        Student student = studentRepository.findByUuid(uuid);
        if(student == null){
            return null;
        }
        student.setProfile(studentUpdateDto.profile());
        student.setUserName(studentUpdateDto.userName());
        student.setEmail(studentUpdateDto.email());
        student.setBirthOfDate(studentUpdateDto.birdOfDate());
        Student updatedStudent = studentRepository.update(student);
        if(updatedStudent == null){
            return null;
        }
        return studentMapper.mapFromStudentToStudentResponseDto(updatedStudent);
    }
    @Override
    public StudentResponseDto searchByUuid(String uuid) {
        Student student = studentRepository.findByUuid(uuid);
        if(student == null){
            return null;
        }
        return studentMapper.mapFromStudentToStudentResponseDto(
                studentRepository.findById(
                        student.getId()
                )
        );
    }
    @Override
    public List<StudentResponseDto> searchStudentByName(String name) {
        return List.of();
    }
    @Override
    public List<StudentResponseDto> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(studentMapper::mapFromStudentToStudentResponseDto)
                .toList();
    }
}
