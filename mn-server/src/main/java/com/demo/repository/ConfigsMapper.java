package com.demo.repository;

import com.demo.entity.Configs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConfigsMapper extends JpaRepository<Configs, Long> {
    @Query(value = "select * from configs where app = ?1 and env = ?2 and ns = ?3", nativeQuery = true)
    List<Configs> list(String app, String env, String ns);

    @Modifying
    @Query(value = "update `configs` set pval = ?5 where app = ?1 and env = ?2 and ns = ?3 and pkey = ?4", nativeQuery = true)
    int updateByAppAndEnvAndNs(String app, String env, String ns, String pKey, String pVal);
}
