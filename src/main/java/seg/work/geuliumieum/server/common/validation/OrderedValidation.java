package seg.work.geuliumieum.server.common.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.hibernate.validator.group.GroupSequenceProvider;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@GroupSequenceProvider(CommonGroupSequenceProvider.class)
public @interface OrderedValidation {

}

