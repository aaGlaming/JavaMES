def score_sequence(sequence, orders):
    by_code = {order["code"]: order for order in orders}
    cursor = 0.0
    weighted = 0.0
    for code in sequence:
        order = by_code[code]
        cursor += float(order["processHours"])
        late = cursor - float(order["dueHour"])
        if late < 0:
            late = 0.0
        weighted += late * int(order["weight"])
    return weighted, cursor


def edd_sequence(orders):
    ordered = sorted(orders, key=lambda order: (float(order["dueHour"]), order["code"]))
    return [order["code"] for order in ordered]


def propose_sequence(orders):
    edd = edd_sequence(orders)
    if not orders:
        return edd, edd
    heaviest = max(orders, key=lambda order: (int(order["weight"]), order["code"]))["code"]
    moved = [heaviest] + [code for code in edd if code != heaviest]
    if score_sequence(moved, orders)[0] < score_sequence(edd, orders)[0]:
        return edd, moved
    return edd, edd
