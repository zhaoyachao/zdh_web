package com.zyc.zdh.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class FileStorageFactory {

    private final Map<String, FileStorageService> storageMap;

    @Autowired
    public FileStorageFactory(List<FileStorageService> storageServiceList) {
        storageMap = storageServiceList.stream()
                .collect(Collectors.toMap(
                        FileStorageService::getStorageType,
                        Function.identity()
                ));
    }

    /**
     * 根据类型获取存储实现
     */
    public FileStorageService getByType(String storageType) {
        FileStorageService service = storageMap.get(storageType);
        if (service == null) {
            throw new RuntimeException("不支持的存储类型：" + storageType);
        }
        return service;
    }
}
