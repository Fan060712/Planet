package com.planetlive.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HtmlUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.planetlive.common.exception.BusinessException;
import com.planetlive.dto.UserWorkCreateDTO;
import com.planetlive.entity.UserWork;
import com.planetlive.entity.UserWorkLike;
import com.planetlive.mapper.UserWorkLikeMapper;
import com.planetlive.mapper.UserWorkMapper;
import com.planetlive.security.LoginUser;
import com.planetlive.service.UserWorkService;
import com.planetlive.util.SecurityUtils;
import com.planetlive.vo.UploadImageVO;
import com.planetlive.vo.UserWorkVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserWorkServiceImpl implements UserWorkService {

    private final UserWorkMapper userWorkMapper;
    private final UserWorkLikeMapper userWorkLikeMapper;
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/gif");

    @Value("${app.base-url:}")
    private String baseUrl;
    @Value("${app.upload.base-dir}")
    private String uploadBaseDir;
    @Value("${app.upload.max-size}")
    private long maxSize;
    @Value("${app.upload.max-width}")
    private int maxWidth;

    @Override
    public Page<UserWorkVO> listAll(long current, long size, String sort) {
        LoginUser lu = SecurityUtils.requireLoginUser();
        Page<UserWorkVO> page = new Page<>(current, size);
        IPage<UserWorkVO> result;
        try {
            result = userWorkMapper.selectAllWithUserAndLikeStatus(page, lu.getUserId());
        } catch (Exception e) {
            log.warn("点赞状态查询失败（pl_user_work_like 表可能不存在），降级为不带点赞状态: {}", e.getMessage());
            result = userWorkMapper.selectAllWithUser(page);
        }
        for (UserWorkVO item : result.getRecords()) {
            String normalized = normalizeImageUrl(item.getImageUrl(), item.getId());
            if (!StrUtil.equals(normalized, item.getImageUrl())) {
                item.setImageUrl(normalized);
            }
            if (item.getLiked() == null) {
                item.setLiked(false);
            }
        }
        return (Page<UserWorkVO>) result;
    }

    @Override
    public Page<UserWorkVO> listMine(long current, long size, String sort) {
        LoginUser lu = SecurityUtils.requireLoginUser();
        Page<UserWork> page = userWorkMapper.selectPage(
                new Page<>(current, size),
                new LambdaQueryWrapper<UserWork>()
                        .eq(UserWork::getUserId, lu.getUserId())
                        .orderBy(true, !"desc".equalsIgnoreCase(sort), UserWork::getCreatedAt));
        for (UserWork item : page.getRecords()) {
            String normalized = normalizeImageUrl(item.getImageUrl(), item.getId());
            if (!StrUtil.equals(normalized, item.getImageUrl())) {
                item.setImageUrl(normalized);
                userWorkMapper.updateById(item);
            }
        }
        Page<UserWorkVO> result = new Page<>(current, size, page.getTotal());
        result.setRecords(BeanUtil.copyToList(page.getRecords(), UserWorkVO.class));
        return result;
    }

    @Override
    public UploadImageVO uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择图片文件");
        }
        if (file.getSize() > maxSize) {
            throw new BusinessException("图片大小不能超过 10MB");
        }
        String contentType = file.getContentType();
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new BusinessException("仅支持 JPG/PNG/GIF 格式");
        }
        try {
            Path folder = Paths.get(uploadBaseDir, "works", LocalDate.now().toString()).toAbsolutePath().normalize();
            Files.createDirectories(folder);
            String ext = "image/gif".equals(contentType) ? "gif" : "jpg";
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            Path target = folder.resolve(fileName);

            Integer width = null;
            Integer height = null;

            if ("image/gif".equals(contentType)) {
                Files.copy(file.getInputStream(), target);
            } else {
                BufferedImage src = ImageIO.read(file.getInputStream());
                if (src == null) {
                    throw new BusinessException("文件不是有效图片");
                }
                int w = src.getWidth();
                int h = src.getHeight();
                if (w > maxWidth) {
                    int scaledHeight = (int) Math.round((double) h * maxWidth / w);
                    BufferedImage scaled = new BufferedImage(maxWidth, scaledHeight, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = scaled.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    g.drawImage(src, 0, 0, maxWidth, scaledHeight, null);
                    g.dispose();
                    src = scaled;
                }
                width = src.getWidth();
                height = src.getHeight();
                ImageIO.write(src, "jpg", target.toFile());
            }

            String relative = target.toString().replace(Paths.get(uploadBaseDir).toAbsolutePath().normalize().toString(), "")
                    .replace(File.separatorChar, '/');
            String url;
            if (StrUtil.isNotBlank(baseUrl)) {
                url = baseUrl + "/api/uploads" + (relative.startsWith("/") ? relative : "/" + relative);
            } else {
                url = "/api/uploads" + (relative.startsWith("/") ? relative : "/" + relative);
            }
            return new UploadImageVO(url, width, height, Files.size(target), contentType, relative);
        } catch (IOException e) {
            throw new BusinessException("图片上传失败，请稍后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserWorkVO saveMine(UserWorkCreateDTO dto, UploadImageVO uploadImage) {
        LoginUser lu = SecurityUtils.requireLoginUser();
        UserWork w = new UserWork();
        w.setUserId(lu.getUserId());
        w.setTitle(HtmlUtil.escape(StrUtil.trim(dto.getTitle())));
        w.setContentHtml(sanitizeHtml(dto.getContentHtml()));
        w.setContentText(HtmlUtil.escape(StrUtil.blankToDefault(dto.getContentText(), "")));
        w.setImageUrl(uploadImage.getUrl());
        w.setImageWidth(uploadImage.getWidth());
        w.setImageHeight(uploadImage.getHeight());
        w.setImageSize(uploadImage.getSize());
        w.setImageMime(uploadImage.getMimeType());
        w.setImageStoragePath(uploadImage.getStoragePath());
        w.setLikeCount((int) (Math.random() * 500));
        userWorkMapper.insert(w);
        return BeanUtil.toBean(w, UserWorkVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMine(Long id) {
        LoginUser lu = SecurityUtils.requireLoginUser();
        UserWork w = userWorkMapper.selectById(id);
        if (w == null || !w.getUserId().equals(lu.getUserId())) {
            throw new BusinessException("作品不存在或无权删除");
        }
        userWorkMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long workId) {
        LoginUser lu = SecurityUtils.requireLoginUser();
        UserWork w = userWorkMapper.selectById(workId);
        if (w == null) {
            throw new BusinessException("作品不存在");
        }
        int exists = userWorkLikeMapper.countByWorkIdAndUserId(workId, lu.getUserId());
        if (exists > 0) {
            throw new BusinessException("已经点过赞了");
        }
        UserWorkLike like = new UserWorkLike();
        like.setWorkId(workId);
        like.setUserId(lu.getUserId());
        userWorkLikeMapper.insert(like);
        w.setLikeCount(w.getLikeCount() == null ? 1 : w.getLikeCount() + 1);
        userWorkMapper.updateById(w);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlike(Long workId) {
        LoginUser lu = SecurityUtils.requireLoginUser();
        UserWork w = userWorkMapper.selectById(workId);
        if (w == null) {
            throw new BusinessException("作品不存在");
        }
        int deleted = userWorkLikeMapper.delete(
                new LambdaQueryWrapper<UserWorkLike>()
                        .eq(UserWorkLike::getWorkId, workId)
                        .eq(UserWorkLike::getUserId, lu.getUserId()));
        if (deleted > 0) {
            w.setLikeCount(Math.max(0, (w.getLikeCount() == null ? 0 : w.getLikeCount()) - 1));
            userWorkMapper.updateById(w);
        }
    }

    @Override
    public boolean likeStatus(Long workId) {
        LoginUser lu = SecurityUtils.requireLoginUser();
        return userWorkLikeMapper.countByWorkIdAndUserId(workId, lu.getUserId()) > 0;
    }

    private String sanitizeHtml(String html) {
        String escaped = HtmlUtil.escape(StrUtil.blankToDefault(html, ""));
        escaped = escaped.replace("\n", "<br/>");
        String[] allowTags = {"br", "b", "strong", "i", "em"};
        for (String tag : allowTags) {
            escaped = escaped.replace("&lt;" + tag + "&gt;", "<" + tag + ">")
                    .replace("&lt;/" + tag + "&gt;", "</" + tag + ">");
        }
        return escaped;
    }

    private String normalizeImageUrl(String imageUrl, Long id) {
        if (StrUtil.isBlank(imageUrl)) {
            return fullUrl("/api/works/placeholder/" + id + ".svg");
        }
        if (imageUrl.startsWith("/images/")) {
            return fullUrl("/api/works/placeholder/" + id + ".svg");
        }
        if (imageUrl.startsWith("/api/uploads/")) {
            String relative = imageUrl.substring("/api/uploads/".length());
            Path file = Paths.get(uploadBaseDir).resolve(relative).normalize();
            if (!Files.exists(file)) {
                return fullUrl("/api/works/placeholder/" + id + ".svg");
            }
        }
        return imageUrl;
    }

    private String fullUrl(String path) {
        if (StrUtil.isNotBlank(baseUrl)) {
            return baseUrl + path;
        }
        return path;
    }
}
