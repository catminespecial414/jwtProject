package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.dto.Interact;
import com.example.entity.dto.Topic;
import com.example.entity.vo.response.TopicPreviewVO;
import org.apache.ibatis.annotations.*;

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

    @Select("select count(*) from db_topic_interact where tid = ${tid} and type = #{type}")
    int interactCount(@Param("tid") int tid, @Param("type") String type);

    @Select("select count(*) from db_topic_interact where tid = ${tid} and uid = ${uid};")
    int userInteractCount(@Param("tid") int tid, @Param("uid") int uid);

    @Select("""
                    select db_topic.* from db_topic_interact
                       right join db_topic on tid = db_topic.id
                        where db_topic_interact.uid = #{uid} and db_topic_interact.type = 'collect'
            """)
    List<Topic> getCollects(@Param("uid") int uid);

    @Delete("delete from db_topic_interact where tid = #{tid};")
    int deleteCollect(@Param("tid") int tid);
}
