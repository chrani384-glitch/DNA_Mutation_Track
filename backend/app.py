from flask import Flask, request, jsonify
from flask_cors import CORS

app = Flask(__name__)
CORS(app)

CODON_TABLE = {
    'TTT':'Phe','TTC':'Phe','TTA':'Leu','TTG':'Leu',
    'CTT':'Leu','CTC':'Leu','CTA':'Leu','CTG':'Leu',
    'ATT':'Ile','ATC':'Ile','ATA':'Ile','ATG':'Met',
    'GTT':'Val','GTC':'Val','GTA':'Val','GTG':'Val',
    'TCT':'Ser','TCC':'Ser','TCA':'Ser','TCG':'Ser',
    'CCT':'Pro','CCC':'Pro','CCA':'Pro','CCG':'Pro',
    'ACT':'Thr','ACC':'Thr','ACA':'Thr','ACG':'Thr',
    'GCT':'Ala','GCC':'Ala','GCA':'Ala','GCG':'Ala',
    'TAT':'Tyr','TAC':'Tyr','TAA':'Stop','TAG':'Stop',
    'CAT':'His','CAC':'His','CAA':'Gln','CAG':'Gln',
    'AAT':'Asn','AAC':'Asn','AAA':'Lys','AAG':'Lys',
    'GAT':'Asp','GAC':'Asp','GAA':'Glu','GAG':'Glu',
    'TGT':'Cys','TGC':'Cys','TGA':'Stop','TGG':'Trp',
    'CGT':'Arg','CGC':'Arg','CGA':'Arg','CGG':'Arg',
    'AGT':'Ser','AGC':'Ser','AGA':'Arg','AGG':'Arg',
    'GGT':'Gly','GGC':'Gly','GGA':'Gly','GGG':'Gly',
}

def get_codon_and_aa(seq, position):
    codon_index = position // 3
    codon_start = codon_index * 3
    if codon_start + 3 <= len(seq):
        codon = seq[codon_start:codon_start+3]
        aa = CODON_TABLE.get(codon, '?')
        return codon, aa, codon_index + 1
    return '???', '?', 0

def classify_mutation(ref_aa, mut_aa):
    if ref_aa == mut_aa:
        return 'Synonymous'
    elif mut_aa == 'Stop':
        return 'Nonsense'
    elif ref_aa == 'Stop':
        return 'Readthrough'
    else:
        return 'Missense'

def detect_mutations(seq1, seq2):
    seq1 = seq1.upper().strip()
    seq2 = seq2.upper().strip()
    mutations = []

    min_len = min(len(seq1), len(seq2))
    max_len = max(len(seq1), len(seq2))

    # Substitutions
    for i in range(min_len):
        if seq1[i] != seq2[i]:
            ref_codon, ref_aa, codon_pos = get_codon_and_aa(seq1, i)
            mut_codon, mut_aa, _ = get_codon_and_aa(seq2, i)
            mut_class = classify_mutation(ref_aa, mut_aa)
            mutations.append({
                'type': 'Substitution',
                'position': i + 1,
                'ref_base': seq1[i],
                'mut_base': seq2[i],
                'ref_codon': ref_codon,
                'mut_codon': mut_codon,
                'ref_aa': ref_aa,
                'mut_aa': mut_aa,
                'codon_position': codon_pos,
                'classification': mut_class,
                'description': f'Pos {i+1}: {seq1[i]}>{seq2[i]} | Codon {codon_pos}: {ref_codon}>{mut_codon} | {ref_aa}>{mut_aa} ({mut_class})'
            })

    # Insertion
    if len(seq2) > len(seq1):
        inserted = seq2[min_len:]
        mutations.append({
            'type': 'Insertion',
            'position': min_len + 1,
            'ref_base': '-',
            'mut_base': inserted,
            'ref_codon': '---',
            'mut_codon': '---',
            'ref_aa': '-',
            'mut_aa': '-',
            'codon_position': 0,
            'classification': 'Frameshift' if len(inserted) % 3 != 0 else 'In-frame insertion',
            'description': f'Insertion at pos {min_len+1}: +{inserted} ({len(inserted)} bp)'
        })

    # Deletion
    elif len(seq1) > len(seq2):
        deleted = seq1[min_len:]
        mutations.append({
            'type': 'Deletion',
            'position': min_len + 1,
            'ref_base': deleted,
            'mut_base': '-',
            'ref_codon': '---',
            'mut_codon': '---',
            'ref_aa': '-',
            'mut_aa': '-',
            'codon_position': 0,
            'classification': 'Frameshift' if len(deleted) % 3 != 0 else 'In-frame deletion',
            'description': f'Deletion at pos {min_len+1}: -{deleted} ({len(deleted)} bp)'
        })

    # Statistics
    sub_count = sum(1 for m in mutations if m['type'] == 'Substitution')
    ins_count = sum(1 for m in mutations if m['type'] == 'Insertion')
    del_count = sum(1 for m in mutations if m['type'] == 'Deletion')
    syn_count = sum(1 for m in mutations if m['classification'] == 'Synonymous')
    mis_count = sum(1 for m in mutations if m['classification'] == 'Missense')
    non_count = sum(1 for m in mutations if m['classification'] == 'Nonsense')

    matched = sum(1 for a, b in zip(seq1, seq2) if a == b)
    similarity = round(matched / max_len * 100, 2)

    return {
        'sequence1': seq1,
        'sequence2': seq2,
        'length1': len(seq1),
        'length2': len(seq2),
        'mutations': mutations,
        'total_mutations': len(mutations),
        'substitutions': sub_count,
        'insertions': ins_count,
        'deletions': del_count,
        'synonymous': syn_count,
        'missense': mis_count,
        'nonsense': non_count,
        'similarity_percent': similarity,
        'mutation_rate': round(100 - similarity, 2),
        'is_identical': len(mutations) == 0
    }

@app.route('/api/health', methods=['GET'])
def health():
    return jsonify({'status': 'running', 'message': 'DNA Mutation Tracker Backend alive!'})

@app.route('/api/analyze', methods=['POST'])
def analyze():
    data = request.get_json()
    seq1 = data.get('sequence1', '').strip()
    seq2 = data.get('sequence2', '').strip()
    if not seq1 or not seq2:
        return jsonify({'error': 'Both sequences required'}), 400
    result = detect_mutations(seq1, seq2)
    return jsonify({'success': True, 'result': result})

if __name__ == '__main__':
    print("=" * 50)
    print("  DNA Mutation Tracker Backend")
    print("  Running at: http://localhost:5002")
    print("=" * 50)
    app.run(debug=True, host='0.0.0.0', port=5002)