package ru.moskalenko.hr_platform.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.moskalenko.hr_platform.user.dto.StudentProfileMeResponse;
import ru.moskalenko.hr_platform.user.dto.StudentProfilePublicResponse;
import ru.moskalenko.hr_platform.user.dto.UserMeResponse;
import ru.moskalenko.hr_platform.user.dto.UserProfileResponse;
import ru.moskalenko.hr_platform.user.dto.UserPublicResponse;
import ru.moskalenko.hr_platform.user.entity.StudentProfile;
import ru.moskalenko.hr_platform.user.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserProfileResponse toProfileResponse(User user);

    @Mapping(source = "user.id", target = "id")
    @Mapping(source = "profile.institute", target = "studentProfile.institute")
    @Mapping(source = "profile.groupName", target = "studentProfile.groupName")
    @Mapping(source = "profile.course", target = "studentProfile.course")
    UserPublicResponse toPublicResponse(User user, StudentProfile profile);

    @Mapping(source = "user.id", target = "id")
    @Mapping(source = "profile.id", target = "studentProfile.id")
    @Mapping(source = "profile.institute", target = "studentProfile.institute")
    @Mapping(source = "profile.groupName", target = "studentProfile.groupName")
    @Mapping(source = "profile.course", target = "studentProfile.course")
    UserMeResponse toMeResponse(User user, StudentProfile profile);
}