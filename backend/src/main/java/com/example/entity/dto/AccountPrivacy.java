package com.example.entity.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.entity.BaseData;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@Data
@TableName("db_account_privacy_status")
public class AccountPrivacy implements BaseData {
    @TableId(type = IdType.AUTO)
    private final Integer id;
    private Integer phone = 0;
    private Integer email = 0;
    private Integer wx = 0;
    private Integer qq = 0;
    private Integer sex = 0;
    public String[] hiddenFields(){
        List<String> strings = new ArrayList<>();
        Field[] fields = this.getClass().getDeclaredFields();
        for(Field field : fields){
            try {
                if(field.getType().equals(Boolean.class) && !field.getBoolean(this))
                    strings.add(field.getName());
            } catch (Exception ignored) {}
        }
        return strings.toArray(String[]::new);
    }
}