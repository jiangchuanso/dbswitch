// Copyright tang.  All rights reserved.
// https://gitee.com/inrgihc/dbswitch
//
// Use of this source code is governed by a BSD-style license
/////////////////////////////////////////////////////////////
package org.dromara.dbswitch.product.postgresql;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.sql.Types;
import java.util.Collections;
import javax.sql.DataSource;
import org.dromara.dbswitch.common.type.ProductTypeEnum;
import org.dromara.dbswitch.core.features.ProductFeatures;
import org.dromara.dbswitch.core.provider.ProductFactoryProvider;
import org.dromara.dbswitch.core.provider.meta.MetadataProvider;
import org.dromara.dbswitch.core.schema.ColumnDescription;
import org.dromara.dbswitch.core.schema.ColumnMetaData;
import org.junit.Test;

public class PostgresJsonDdlTest {

  private final PostgresMetadataQueryProvider provider =
      new PostgresMetadataQueryProvider(new TestFactoryProvider(ProductTypeEnum.POSTGRESQL));

  @Test
  public void shouldGenerateJsonColumnForJsonSourceType() {
    ColumnMetaData meta = column("payload", Types.OTHER, "json", -1);

    assertEquals("JSON", meta.getJsonTypeName());
    String ddl = ddl(meta);
    assertTrue(ddl, ddl.contains("\"payload\"   JSON"));
    assertFalse(ddl, ddl.contains("TEXT"));
  }

  @Test
  public void shouldGenerateJsonbColumnForJsonbSourceType() {
    ColumnMetaData meta = column("payload", Types.OTHER, " JSONB ", -1);

    assertEquals("JSONB", meta.getJsonTypeName());
    String ddl = ddl(meta);
    assertTrue(ddl, ddl.contains("\"payload\"   JSONB"));
    assertFalse(ddl, ddl.contains("TEXT"));
  }

  @Test
  public void shouldKeepVarcharForNonJsonStringColumn() {
    ColumnMetaData meta = column("name", Types.VARCHAR, "varchar", 64);

    assertNull(meta.getJsonTypeName());
    String ddl = ddl(meta);
    assertTrue(ddl, ddl.contains("\"name\"   VARCHAR(64)"));
    assertFalse(ddl, ddl.contains("JSON"));
  }

  private String ddl(ColumnMetaData meta) {
    return provider.getFieldDefinition(meta, Collections.emptyList(), false, false, false);
  }

  private ColumnMetaData column(String name, int sqlType, String typeName, int displaySize) {
    ColumnDescription description = new ColumnDescription();
    description.setFieldName(name);
    description.setLabelName(name);
    description.setFieldType(sqlType);
    description.setFieldTypeName(typeName);
    description.setDisplaySize(displaySize);
    description.setPrecisionSize(0);
    description.setScaleSize(0);
    description.setProductType(ProductTypeEnum.POSTGRESQL);
    return description.getMetaData();
  }

  private static class TestFactoryProvider implements ProductFactoryProvider {

    private final ProductTypeEnum productType;

    TestFactoryProvider(ProductTypeEnum productType) {
      this.productType = productType;
    }

    @Override
    public ProductTypeEnum getProductType() {
      return productType;
    }

    @Override
    public DataSource getDataSource() {
      return null;
    }

    @Override
    public ProductFeatures getProductFeatures() {
      return null;
    }

    @Override
    public MetadataProvider createMetadataQueryProvider() {
      return null;
    }
  }
}
