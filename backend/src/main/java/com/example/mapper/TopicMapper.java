package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.dto.Interact;
import com.example.entity.dto.Topic;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TopicMapper extends BaseMapper<Topic> {

    @Insert("""
                <script>
                insert ignore into db_topic_interact values 
                <foreach collection = "interacts" item="item" seperator = ",">
                 (#{item.tid}, #{item.uid},  #{item.state}, #{item.type}, #{item.time})
                 </foreach>
               </script> 
            """)
    void addInteract(List<Interact> interacts);

    @Delete("""
                <script>
                delete from db_topic_interact where 
                <foreach collection = "interacts" item="item" sperator = " or ">
                 (tid = #{item.tid} and uid = #{item.uid} and type = #{item.type})
                 </foreach>
               </script> 
            """)
    void deleteInteract(List<Interact> interacts);

}
