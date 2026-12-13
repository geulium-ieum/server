package seg.work.geuliumieum.server.common.validation;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.validator.spi.group.DefaultGroupSequenceProvider;

public class CommonGroupSequenceProvider implements DefaultGroupSequenceProvider<Object> {

    @Override
    public List<Class<?>> getValidationGroups(Object object) {
        List<Class<?>> defaultGroupSequence = new ArrayList<>();

        // 기본 그룹(그룹 미지정 어노테이션) 검증을 위해 현재 DTO 클래스 추가
        if (object != null) {
            defaultGroupSequence.add(object.getClass());
        }

        // 지정한 순서대로 그룹 추가
        defaultGroupSequence.add(ValidationGroups.NotBlankGroup.class);
        defaultGroupSequence.add(ValidationGroups.SizeGroup.class);
        defaultGroupSequence.add(ValidationGroups.PatternGroup.class);

        return defaultGroupSequence;
    }
}

