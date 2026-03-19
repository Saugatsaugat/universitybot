package com.saugat.universitybot.mapper;

import com.saugat.universitybot.model.CrawledPage;
import com.saugat.universitybot.wrapper.CrawledPageVo;
import org.mapstruct.Mapper;

@Mapper(config = IMapperConfig.class, uses = {})
public abstract class CrawledPageMapper implements IBaseMapper<CrawledPage, CrawledPageVo> {
}
