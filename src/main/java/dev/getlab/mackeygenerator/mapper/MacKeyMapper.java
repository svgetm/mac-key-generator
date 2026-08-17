package dev.getlab.mackeygenerator.mapper;

import dev.getlab.mackeygenerator.dto.MacKeyResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MacKeyMapper {

    @Mapping(target = "macKey", source = "macKey")
    MacKeyResponse toResponse(String macKey);
}
