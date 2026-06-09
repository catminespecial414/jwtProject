package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.dto.Topic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TopicMapper extends BaseMapper<Topic> {
//    @Select("""
//                select * from db_topic
//                    left join account on db_topic.uid = account.id
//                     where type= #{type}
//                         order by db_topic.${filter} desc
//                         limit #{start} , 10
//            """)
//    List<Topic> TopicListByTypeAndFilter(int start, int type ,String filter);
//
//    @Select("""
//                select * from db_topic
//                    left join account on db_topic.uid = account.id
//                         order by db_topic.${filter} desc
//                         limit #{start} , 10
//            """)
//    List<Topic> TopicList(int start, String filter);
}
