package Student.Management.System.Cover.all.spring.boot.early.feauters.Model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Gender {
    male,female;
    @JsonCreator
    public static Gender fromString(String value){
        return Gender.valueOf(value.toLowerCase());
    }
}
