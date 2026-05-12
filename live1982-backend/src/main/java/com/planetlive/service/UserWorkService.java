package com.planetlive.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.planetlive.dto.UserWorkCreateDTO;
import com.planetlive.vo.UploadImageVO;
import com.planetlive.vo.UserWorkVO;
import org.springframework.web.multipart.MultipartFile;

public interface UserWorkService {
    Page<UserWorkVO> listMine(long current, long size, String sort);

    Page<UserWorkVO> listAll(long current, long size, String sort);

    UploadImageVO uploadImage(MultipartFile file);

    UserWorkVO saveMine(UserWorkCreateDTO dto, UploadImageVO uploadImage);

    void removeMine(Long id);

    void like(Long workId);

    void unlike(Long workId);

    boolean likeStatus(Long workId);
}
