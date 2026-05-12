package com.planetlive.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.planetlive.entity.*;
import com.planetlive.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class DemoDataLoader implements ApplicationRunner {

    private final UserMapper userMapper;
    private final NewsMapper newsMapper;
    private final TourCityMapper tourCityMapper;
    private final ConcertResourceMapper concertResourceMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (userMapper.selectCount(new LambdaQueryWrapper<>()) > 0) {
            return;
        }
        log.info("初始化演示数据…");
        User fan = new User();
        fan.setUsername("fan");
        fan.setPassword(passwordEncoder.encode("123456"));
        fan.setNickname("星星");
        fan.setEmail("fan@example.com");
        fan.setStatus(1);
        userMapper.insert(fan);

        LocalDateTime now = LocalDateTime.now();
        insertNews(now);
        insertCities();
        insertResources();
        log.info("演示数据就绪。默认账号 fan / 123456");
    }

    private void insertNews(LocalDateTime now) {
        addNews("开往1982 巡演官宣：新增多城站次", "未·LIVE 巡回演唱会公布新一轮城市与开票信息。", "/images/news-1.jpg", now.minusDays(1));
        addNews("舞台视觉「时光列车」幕后解析", "解读本次巡演舞美与灯光团队的设计理念。", "/images/news-2.jpg", now.minusDays(3));
        addNews("经典曲目焕新编曲，现场乐队访谈", "音乐总监分享本场次曲目编排与互动彩蛋。", "/images/news-3.jpg", now.minusDays(5));
        addNews("歌迷应援规范与场馆文明倡议", "请配合安检与现场秩序，共同守护演出体验。", "/images/news-4.jpg", now.minusDays(7));
    }

    private void addNews(String title, String summary, String coverUrl, LocalDateTime t) {
        News n = new News();
        n.setTitle(title);
        n.setSummary(summary);
        n.setCoverUrl(coverUrl);
        n.setContent("<p>" + summary + "</p>");
        n.setPublishedAt(t);
        n.setCreatedAt(t);
        newsMapper.insert(n);
    }

    private void insertCities() {
        addCity("上海", 121.4737, 31.2304, "梅赛德斯-奔驰文化中心", "2024-03-22 / 03-23", "双日连开 · 360 环绕舞台");
        addCity("成都", 104.0665, 30.5723, "东安湖体育公园多功能体育馆", "2024-03-30", "川渝歌迷大合唱夜");
        addCity("深圳", 114.0579, 22.5431, "深圳大运中心体育馆", "2024-04-12", "滨海城市限定灯光");
        addCity("北京", 116.4074, 39.9042, "凯迪拉克中心", "2024-04-20 / 04-21", "返场安可经典组曲");
        addCity("杭州", 120.1551, 30.2741, "奥体中心体育馆", "2024-05-01", "五一假期特别舞美");
        addCity("新加坡", 103.8198, 1.3521, "Indoor Stadium", "2024-07-28", "海外站 · 华语现场");
    }

    private void addCity(String name, double lng, double lat, String venue, String time, String highlight) {
        TourCity c = new TourCity();
        c.setCityName(name);
        c.setLng(lng);
        c.setLat(lat);
        c.setVenue(venue);
        c.setShowTime(time);
        c.setHighlight(highlight);
        tourCityMapper.insert(c);
    }

    private void insertResources() {
        res("tour", "2024 巡演总览", "时间线串联各站亮点与主题篇章。", "/images/res-tour-timeline.jpg");
        res("song", "《天下》现场版", "大合唱曲目，编曲加入交响化铺陈。", "/images/res-song-tianxia.jpg");
        res("song", "《这，就是爱》", "经典情歌，灯光与激光矩阵配合副歌。", "/images/res-song-love.jpg");
        res("stage", "时光列车舞美", "轨道式升降舞台与环形屏联动。", "/images/res-stage-train.jpg");
        res("stage", "星空顶灯光设计", "RGB 激光与雾机营造沉浸式星空。", "/images/res-stage-sky.jpg");
        res("theme", "开往1982 主视觉", "复古与未来并置的列车符号与年份元素。", "/images/res-theme-1982.jpg");
        res("theme", "未·LIVE 品牌延展", "统一字体与紫蓝主色体系。", "/images/res-theme-brand.jpg");
        res("tour", "互动点歌环节", "歌迷票选曲目实时上屏。", "/images/res-tour-interact.jpg");
    }

    private void res(String type, String title, String summary, String cover) {
        ConcertResource r = new ConcertResource();
        r.setResType(type);
        r.setTitle(title);
        r.setSummary(summary);
        r.setCoverUrl(cover);
        r.setDetail("<p>" + summary + "</p><p>更多内容可在现场与官方渠道获取。</p>");
        concertResourceMapper.insert(r);
    }
}
