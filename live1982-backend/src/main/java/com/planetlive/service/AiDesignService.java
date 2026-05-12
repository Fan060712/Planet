package com.planetlive.service;

import com.planetlive.dto.AiDesignRequestDTO;
import com.planetlive.vo.AiDesignResultVO;

public interface AiDesignService {
    AiDesignResultVO generate(AiDesignRequestDTO dto);

    AiDesignResultVO quota();
}
