package com.example.demo.mapper;

import com.example.demo.domain.Share;
import org.apache.ibatis.annotations.Param;

public interface ShareMapper {
    int insertShare(Share share);
    Share findShareByToken(@Param("token") String token);
    int revokeShare(@Param("token") String token);
}
