package view;

import controller.StudentController;
import model.dto.StudentCreateDto;
import model.dto.StudentResponseDto;
import model.dto.StudentUpdateDto;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.CellStyle;
import org.nocrala.tools.texttablefmt.Table;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class UI {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static StudentController studentController
             = new StudentController();

    private static String readLine(String prompt){
        System.out.print(prompt);
        return SCANNER.nextLine();
    }

    private static StudentCreateDto insertStudentData(){
        System.out.println("[+] Create user feature");
        String name = readLine("[+] Insert student's name: ");
        String email = readLine("[+] Insert student's email: ");
        String pass = readLine("[+] Insert student's password: ");
        String dateText = readLine("[+] Insert birth of date (YYYY-MM-DD, blank to skip): ");
        LocalDate bod = dateText.isBlank() ? null : LocalDate.parse(dateText);
        return new StudentCreateDto(name,email,pass,bod);
    }

    private static StudentUpdateDto updateStudentData(){
        System.out.println("[+] Update student feature");
        String name = readLine("[+] Update student's name: ");
        String email = readLine("[+] Update student's email: ");
        String profile = readLine("[+] Update student's profile: ");
        String dateText = readLine("[+] Update birth of date (YYYY-MM-DD, blank to skip): ");
        LocalDate bod = dateText.isBlank() ? null : LocalDate.parse(dateText);
        return new StudentUpdateDto(name,email,profile,bod);
    }

    private static void tableDisplay(List<StudentResponseDto> students){
        if(students == null || students.isEmpty()){
            System.out.println("[!] No data found");
            return;
        }
        Table table = new Table(6, BorderStyle.CLASSIC);
        String [] columns = {"UUID","NAME","EMAIL","PROFILE","CARD_ID","BIRTH_OF_DATE"};
        for(String col: columns){
            table.addCell(col,new CellStyle(CellStyle.HorizontalAlign.center));
        }
        // add data
        for(StudentResponseDto s: students){
            table.addCell(s.uuid(),new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.userName(),new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.email(),new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.profile() == null ? "-" : s.profile(),new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.cardId() == null ? "-" : s.cardId(),new CellStyle(CellStyle.HorizontalAlign.center));
            String birthText = s.birthOfDate() == null ? "-" : s.birthOfDate().toString();
            table.addCell(birthText,new CellStyle(CellStyle.HorizontalAlign.center));
        }
        System.out.println(table.render());
    }
    private static void thumbnail(){
        System.out.println("""
                ============== Student Management ===============
                1. Create Student
                2. Search Student by UUID
                3. Update Student by UUID
                4. Delete Student by UUID
                5. View All Students
                0. Exit
                """);
    }
    private static void pressEnterToContinue(){
        System.out.print(">> Press Enter to continue...");
        SCANNER.nextLine();
    }
    public static void getUI(){
        while (true){
            thumbnail();
            String optText = readLine("[+] Insert option: ");
            int opt;
            try{
                opt = Integer.parseInt(optText);
            }catch (NumberFormatException exception){
                System.out.println("Invalid option");
                continue;
            }
            switch (opt){
                case 1 ->{
                    StudentResponseDto studentResponseDto
                            = studentController.createNewStudent(insertStudentData());
                    if(studentResponseDto == null){
                        System.out.println("[!] Insert student failed");
                    }else{
                        tableDisplay(List.of(studentResponseDto));
                    }
                    pressEnterToContinue();
                }
                case 2->{
                    String uuid = readLine("[+] Insert student's UUID: ");
                    StudentResponseDto student = studentController.getByUuid(uuid);
                    if(student == null){
                        System.out.println("[!] Student not found");
                    }else{
                        tableDisplay(List.of(student));
                    }
                    pressEnterToContinue();
                }
                case 3->{
                    String uuid = readLine("[+] Insert student's UUID: ");
                    StudentResponseDto student = studentController.updateByUuid(uuid, updateStudentData());
                    if(student == null){
                        System.out.println("[!] Student not found or update failed");
                    }else{
                        tableDisplay(List.of(student));
                    }
                    pressEnterToContinue();
                }
                case 4->{
                    String uuid = readLine("[+] Insert student's UUID: ");
                    System.out.println("[+] " + studentController.deleteByUuid(uuid));
                    pressEnterToContinue();
                }
                case 5->{
                    tableDisplay(studentController.getAllStudents());
                    pressEnterToContinue();
                }
                case 0->{
                    return;
                }
                default -> {
                    System.out.println("Invalid option");
                }
            }
        }
    }
}
