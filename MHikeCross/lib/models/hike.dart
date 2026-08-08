/// Hike model - represents a planned hike in the app
class Hike {
  final int? id;
  final String name;
  final String location;
  final String date;
  final bool parkingAvailable;
  final double lengthKm;
  final String difficulty;
  final String description;
  final double durationHours;

  /// Create a new hike
  const Hike({
    this.id,
    required this.name,
    required this.location,
    required this.date,
    required this.parkingAvailable,
    required this.lengthKm,
    required this.difficulty,
    this.description = '',
    required this.durationHours,
  });

  /// Create a Hike from database data
  factory Hike.fromMap(Map<String, dynamic> map) {
    return Hike(
      id: map['id'] as int?,
      name: map['name'] as String,
      location: map['location'] as String,
      date: map['date'] as String,
      parkingAvailable: (map['parkingAvailable'] as int) == 1,
      lengthKm: map['lengthKm'] as double,
      difficulty: map['difficulty'] as String,
      description: map['description'] as String? ?? '',
      durationHours: map['durationHours'] as double,
    );
  }

  /// Convert Hike to database format
  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'name': name,
      'location': location,
      'date': date,
      'parkingAvailable': parkingAvailable ? 1 : 0,
      'lengthKm': lengthKm,
      'difficulty': difficulty,
      'description': description,
      'durationHours': durationHours,
    };
  }

  /// Create a copy with updated fields
  Hike copyWith({
    int? id,
    String? name,
    String? location,
    String? date,
    bool? parkingAvailable,
    double? lengthKm,
    String? difficulty,
    String? description,
    double? durationHours,
  }) {
    return Hike(
      id: id ?? this.id,
      name: name ?? this.name,
      location: location ?? this.location,
      date: date ?? this.date,
      parkingAvailable: parkingAvailable ?? this.parkingAvailable,
      lengthKm: lengthKm ?? this.lengthKm,
      difficulty: difficulty ?? this.difficulty,
      description: description ?? this.description,
      durationHours: durationHours ?? this.durationHours,
    );
  }
}
