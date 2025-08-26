package com.demo.service;

import com.demo.entity.Configs;
import com.demo.repository.ConfigsMapper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConfigsService {

    @Autowired
    private ConfigsMapper mapper;

    @Transactional
    public void updateAll(List<Configs> configs) {
        for (Configs config : configs) {
            mapper.updateByAppAndEnvAndNs(config.getApp(), config.getEnv(), config.getNs(), config.getPkey(), config.getPval());
        }
    }
}
