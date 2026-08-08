import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../models/hike.dart';
import '../viewmodels/hike_viewmodel.dart';

/// Screen for adding new hikes or editing existing hikes
class AddEditHikeScreen extends StatefulWidget {
  final Hike? hike;

  const AddEditHikeScreen({Key? key, this.hike}) : super(key: key);

  @override
  State<AddEditHikeScreen> createState() => _AddEditHikeScreenState();
}

class _AddEditHikeScreenState extends State<AddEditHikeScreen> {
  static const _difficulties = ['Easy', 'Moderate', 'Hard'];

  final _formKey = GlobalKey<FormState>();
  final _nameController = TextEditingController();
  final _locationController = TextEditingController();
  final _lengthController = TextEditingController();
  final _durationController = TextEditingController();
  final _descriptionController = TextEditingController();

  DateTime _date = DateTime.now();
  bool _parkingAvailable = false;
  String _difficulty = _difficulties.first;
  bool _isSaving = false;

  @override
  void initState() {
    super.initState();
    final hike = widget.hike;
    if (hike != null) {
      _nameController.text = hike.name;
      _locationController.text = hike.location;
      _lengthController.text = hike.lengthKm.toString();
      _durationController.text = hike.durationHours.toString();
      _descriptionController.text = hike.description;
      _date = DateTime.tryParse(hike.date) ?? DateTime.now();
      _parkingAvailable = hike.parkingAvailable;
      _difficulty = hike.difficulty;
    }
  }

  @override
  void dispose() {
    _nameController.dispose();
    _locationController.dispose();
    _lengthController.dispose();
    _durationController.dispose();
    _descriptionController.dispose();
    super.dispose();
  }

  Future<void> _pickDate() async {
    final picked = await showDatePicker(
      context: context,
      initialDate: _date,
      firstDate: DateTime(2000),
      lastDate: DateTime(2100),
    );
    if (picked != null) {
      setState(() => _date = picked);
    }
  }

  String _formatDate(DateTime date) {
    final y = date.year.toString().padLeft(4, '0');
    final m = date.month.toString().padLeft(2, '0');
    final d = date.day.toString().padLeft(2, '0');
    return '$y-$m-$d';
  }

  Future<void> _saveHike() async {
    if (!_formKey.currentState!.validate()) {
      return;
    }

    setState(() {
      _isSaving = true;
    });

    try {
      final viewModel = Provider.of<HikeViewModel>(context, listen: false);

      final hike = Hike(
        id: widget.hike?.id,
        name: _nameController.text.trim(),
        location: _locationController.text.trim(),
        date: _formatDate(_date),
        parkingAvailable: _parkingAvailable,
        lengthKm: double.parse(_lengthController.text.trim()),
        difficulty: _difficulty,
        description: _descriptionController.text.trim(),
        durationHours: double.parse(_durationController.text.trim()),
      );

      if (widget.hike == null) {
        await viewModel.addHike(hike);
        _showSuccessMessage('Hike added successfully!');
      } else {
        await viewModel.updateHike(hike);
        _showSuccessMessage('Hike updated successfully!');
      }

      if (mounted) {
        Navigator.pop(context);
      }
    } catch (error) {
      _showErrorMessage('Error: ${error.toString()}');
    } finally {
      if (mounted) {
        setState(() {
          _isSaving = false;
        });
      }
    }
  }

  void _showSuccessMessage(String message) {
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(message), backgroundColor: Colors.green),
      );
    }
  }

  void _showErrorMessage(String message) {
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(message), backgroundColor: Colors.red),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final isEditing = widget.hike != null;

    return Scaffold(
      appBar: AppBar(
        title: Text(isEditing ? 'Edit Hike' : 'Add New Hike'),
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Form(
          key: _formKey,
          child: ListView(
            children: [
              _buildNameField(),
              const SizedBox(height: 16),
              _buildLocationField(),
              const SizedBox(height: 16),
              _buildDateField(),
              const SizedBox(height: 16),
              _buildParkingSwitch(),
              const SizedBox(height: 16),
              _buildLengthField(),
              const SizedBox(height: 16),
              _buildDifficultyField(),
              const SizedBox(height: 16),
              _buildDurationField(),
              const SizedBox(height: 16),
              _buildDescriptionField(),
              const SizedBox(height: 24),
              _buildSaveButton(isEditing),
              const SizedBox(height: 16),
              _buildCancelButton(),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildNameField() {
    return TextFormField(
      controller: _nameController,
      decoration: const InputDecoration(
        labelText: 'Hike name *',
        hintText: 'e.g. Snowdon',
        border: OutlineInputBorder(),
      ),
      validator: (value) {
        if (value == null || value.trim().isEmpty) {
          return 'Please enter a hike name';
        }
        return null;
      },
      textInputAction: TextInputAction.next,
    );
  }

  Widget _buildLocationField() {
    return TextFormField(
      controller: _locationController,
      decoration: const InputDecoration(
        labelText: 'Location *',
        hintText: 'e.g. Wales',
        border: OutlineInputBorder(),
      ),
      validator: (value) {
        if (value == null || value.trim().isEmpty) {
          return 'Please enter a location';
        }
        return null;
      },
      textInputAction: TextInputAction.next,
    );
  }

  Widget _buildDateField() {
    return InkWell(
      onTap: _pickDate,
      child: InputDecorator(
        decoration: const InputDecoration(
          labelText: 'Date *',
          border: OutlineInputBorder(),
        ),
        child: Text(_formatDate(_date)),
      ),
    );
  }

  Widget _buildParkingSwitch() {
    return SwitchListTile(
      contentPadding: EdgeInsets.zero,
      title: const Text('Parking available'),
      value: _parkingAvailable,
      onChanged: (value) => setState(() => _parkingAvailable = value),
    );
  }

  Widget _buildLengthField() {
    return TextFormField(
      controller: _lengthController,
      decoration: const InputDecoration(
        labelText: 'Length (km) *',
        hintText: 'e.g. 12.5',
        border: OutlineInputBorder(),
      ),
      keyboardType: const TextInputType.numberWithOptions(decimal: true),
      validator: (value) {
        final parsed = double.tryParse((value ?? '').trim());
        if (parsed == null || parsed <= 0) {
          return 'Length must be a positive number';
        }
        return null;
      },
      textInputAction: TextInputAction.next,
    );
  }

  Widget _buildDifficultyField() {
    return DropdownButtonFormField<String>(
      initialValue: _difficulty,
      decoration: const InputDecoration(
        labelText: 'Difficulty *',
        border: OutlineInputBorder(),
      ),
      items: _difficulties
          .map((d) => DropdownMenuItem(value: d, child: Text(d)))
          .toList(),
      onChanged: (value) => setState(() => _difficulty = value ?? _difficulty),
    );
  }

  Widget _buildDurationField() {
    return TextFormField(
      controller: _durationController,
      decoration: const InputDecoration(
        labelText: 'Estimated duration (hours) *',
        hintText: 'e.g. 6.0',
        border: OutlineInputBorder(),
      ),
      keyboardType: const TextInputType.numberWithOptions(decimal: true),
      validator: (value) {
        final parsed = double.tryParse((value ?? '').trim());
        if (parsed == null || parsed <= 0) {
          return 'Duration must be a positive number';
        }
        return null;
      },
      textInputAction: TextInputAction.next,
    );
  }

  Widget _buildDescriptionField() {
    return TextFormField(
      controller: _descriptionController,
      decoration: const InputDecoration(
        labelText: 'Description (optional)',
        border: OutlineInputBorder(),
        alignLabelWithHint: true,
      ),
      maxLines: 4,
      textInputAction: TextInputAction.done,
    );
  }

  Widget _buildSaveButton(bool isEditing) {
    return ElevatedButton.icon(
      onPressed: _isSaving ? null : _saveHike,
      icon: _isSaving
          ? const SizedBox(
              width: 16,
              height: 16,
              child: CircularProgressIndicator(strokeWidth: 2),
            )
          : Icon(isEditing ? Icons.save : Icons.add),
      label: Text(_isSaving ? 'Saving...' : (isEditing ? 'Update Hike' : 'Add Hike')),
      style: ElevatedButton.styleFrom(padding: const EdgeInsets.symmetric(vertical: 16)),
    );
  }

  Widget _buildCancelButton() {
    return OutlinedButton(
      onPressed: _isSaving ? null : () => Navigator.pop(context),
      child: const Text('Cancel'),
    );
  }
}
