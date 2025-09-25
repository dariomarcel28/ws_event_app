import 'package:intl/intl.dart';

class Event {
  Event({
    required this.id,
    required this.name,
    required this.description,
    this.startDate,
    this.endDate,
    this.status,
    this.createdAt,
    this.updatedAt,
  });

  final int id;
  final String name;
  final String? description;
  final DateTime? startDate;
  final DateTime? endDate;
  final int? status;
  final DateTime? createdAt;
  final DateTime? updatedAt;

  factory Event.fromJson(Map<String, dynamic> json) {
    DateTime? parseDate(dynamic value) {
      if (value == null) {
        return null;
      }
      if (value is String && value.isEmpty) {
        return null;
      }
      return DateTime.tryParse(value.toString());
    }

    return Event(
      id: (json['id'] as num).toInt(),
      name: json['nombreEvento'] as String? ?? json['nombre_evento'] as String? ?? '',
      description: json['descripcionEvento'] as String? ?? json['descripcion_evento'] as String?,
      startDate: parseDate(json['fechaInicio'] ?? json['fecha_inicio']),
      endDate: parseDate(json['fechaFin'] ?? json['fecha_fin']),
      status: (json['estadoEvento'] as num?)?.toInt(),
      createdAt: parseDate(json['fechaCreacion'] ?? json['fecha_creacion']),
      updatedAt: parseDate(json['fechaModificacion'] ?? json['fecha_modificacion']),
    );
  }

  String get dateRange {
    final DateFormat formatter = DateFormat('dd MMM yyyy');
    if (startDate != null && endDate != null) {
      return '${formatter.format(startDate!)} - ${formatter.format(endDate!)}';
    }
    if (startDate != null) {
      return formatter.format(startDate!);
    }
    if (endDate != null) {
      return formatter.format(endDate!);
    }
    return 'Sin fecha';
  }
}
