package com.flowsync.unit;
import com.flowsync.project.SlugService;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class SlugServiceTest{
 @Test void normalizesAndFindsCollisionSuffix(){var s=new SlugService();assertEquals("deja-vu-ci",s.base("Déjà Vu CI!"));
  assertEquals("project",s.base("!!!"));assertEquals("backend-ci-3",s.available("Backend CI",Set.of("backend-ci","backend-ci-2")::contains));}
}
