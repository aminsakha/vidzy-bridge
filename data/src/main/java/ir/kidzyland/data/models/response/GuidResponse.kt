package ir.kidzyland.data.models.response


data class GuidResponse(val entities: List<GuidFieldsItem>)

data class GuidFieldsItem(
    val fields: GuidItem,
)

data class GuidItem(
    val title: FieldValue,
    val guidDescription: FieldValue,
    val link: FieldValue?,
    val tagTreeId: FieldValue,
    val tagTree: FieldValue,
    val buttonTitle: FieldValue?,
    val isActive: FieldValue?,
    val goalCount: FieldValue?,
)