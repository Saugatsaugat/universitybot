package com.saugat.universitybot.mapper;

import com.saugat.universitybot.model.PKEntity;
import com.saugat.universitybot.wrapper.PKEntityVo;
import org.mapstruct.InheritInverseConfiguration;

import java.util.List;

public interface IBaseMapper<E extends PKEntity, W extends PKEntityVo> {
    W toDto(E e);

    @InheritInverseConfiguration
    E fromDto(W v);

    List<W> toDtos(List<E> e);

    List<E> fromDtos(List<W> v);

}
